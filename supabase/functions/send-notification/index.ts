import { SignJWT, importPKCS8 } from "npm:jose@5";
import "@supabase/functions-js/edge-runtime.d.ts";
import { withSupabase } from "@supabase/server";

async function getFirebaseAccessToken(): Promise<string> {
  const clientEmail = Deno.env.get("FIREBASE_CLIENT_EMAIL");
  const privateKey = Deno.env.get("FIREBASE_PRIVATE_KEY");

  if (!clientEmail || !privateKey) {
    throw new Error("Firebase credentials are missing");
  }

  const formattedKey = privateKey.replace(/\\n/g, "\n");
  const key = await importPKCS8(formattedKey, "RS256");

  const now = Math.floor(Date.now() / 1000);

  const jwt = await new SignJWT({
    scope: "https://www.googleapis.com/auth/firebase.messaging",
  })
    .setProtectedHeader({ alg: "RS256", typ: "JWT" })
    .setIssuer(clientEmail)
    .setSubject(clientEmail)
    .setAudience("https://oauth2.googleapis.com/token")
    .setIssuedAt(now)
    .setExpirationTime(now + 3600)
    .sign(key);

  const response = await fetch(
    "https://oauth2.googleapis.com/token",
    {
      method: "POST",
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
      body: new URLSearchParams({
        grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
        assertion: jwt,
      }),
    },
  );

  const data = await response.json();

  if (!response.ok || !data.access_token) {
    console.error("Google OAuth error:", data);
    throw new Error("Failed to obtain Firebase access token");
  }

  return data.access_token;
}

async function sendFirebaseMessage(
  fcmToken: string,
  accessToken: string,
  projectId: string,
  event: {
    id: string;
    type: string;
    title: string;
    body: string;
    target: string;
    createdAt: string;
  },
) {
  const response = await fetch(
    `https://fcm.googleapis.com/v1/projects/${projectId}/messages:send`,
    {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${accessToken}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        message: {
          token: fcmToken,
          data: event,
          android: {
            priority: "HIGH",
          },
        },
      }),
    },
  );

  const result = await response.json();

  if (!response.ok) {
    console.error("FCM error:", result);
    throw new Error("Failed to send FCM message");
  }

  return result;
}

export default {
  fetch: withSupabase(
    { auth: "user" },
    async (req, ctx) => {
      if (req.method !== "POST") {
        return Response.json(
          { error: "Method not allowed" },
          { status: 405 },
        );
      }

      const userId = ctx.userClaims?.id;

      if (!userId) {
        return Response.json(
          { error: "User not found" },
          { status: 401 },
        );
      }

      try {
        const requestData = await req.json().catch(() => ({}));

        const {
          type = "GENERAL",
          title = "Nexus",
          body = "Тестовое push-уведомление успешно получено!",
          target = "notes",
          excludeToken = null,
        } = requestData;

        const { data: devices, error } = await ctx.supabase
          .from("user_devices")
          .select("fcm_token")
          .eq("user_id", userId);

        if (error) {
          console.error("Device query error:", error);
          throw new Error("Failed to get user devices");
        }

        // Не отправляем событие устройству-отправителю
        const targetDevices = devices.filter(
          (device) => device.fcm_token !== excludeToken,
        );

        if (targetDevices.length === 0) {
          return Response.json({
            success: true,
            message: "No other devices to notify",
            sent: 0,
          });
        }

        const accessToken = await getFirebaseAccessToken();
        const projectId = Deno.env.get("FIREBASE_PROJECT_ID");

        if (!projectId) {
          throw new Error("Firebase project ID is missing");
        }

        const event = {
          id: crypto.randomUUID(),
          type,
          title,
          body,
          target,
          createdAt: Date.now().toString(),
        };

        const results = await Promise.all(
          targetDevices.map((device) =>
            sendFirebaseMessage(
              device.fcm_token,
              accessToken,
              projectId,
              event,
            )
          ),
        );

        return Response.json({
          success: true,
          message: "Notifications sent",
          sent: results.length,
        });

      } catch (error) {
        console.error("Notification sending error:", error);

        return Response.json(
          { error: "Failed to send notifications" },
          { status: 500 },
        );
      }
    },
  ),
};
