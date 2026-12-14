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

  const response = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
    },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion: jwt,
    }),
  });

  const data = await response.json();

  if (!response.ok) {
    console.error("Google OAuth error:", data);
    throw new Error("Failed to obtain Firebase access token");
  }

if (!data.access_token) {
   throw new Error("Google OAuth response does not contain access_token");
 }

 return data.access_token;
}

async function sendFirebaseMessage(
  fcmToken: string,
  accessToken: string,
  projectId: string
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
          data: {
            id: crypto.randomUUID(),
            type: "GENERAL",
            title: "Nexus",
            body: "Тестовое push-уведомление успешно получено!",
            target: "notes",
            createdAt: Date.now().toString(),
          },
          android: {
            priority: "HIGH",
          },
        },
      }),
    }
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
          { status: 405 }
        );
      }

      const userId = ctx.userClaims?.id;

      if (!userId) {
        return Response.json(
          { error: "User not found" },
          { status: 401 }
        );
      }

      const { data: devices, error } = await ctx.supabase
        .from("user_devices")
        .select("fcm_token")
        .eq("user_id", userId);

      if (error) {
        console.error("Device query error:", error);

        return Response.json(
          { error: "Failed to get user devices" },
          { status: 500 }
        );
      }

      try {
        const accessToken = await getFirebaseAccessToken();
        const projectId = Deno.env.get("FIREBASE_PROJECT_ID");

        if (!projectId) {
          throw new Error("Firebase project ID is missing");
        }

        const results = await Promise.all(
          devices.map((device) =>
            sendFirebaseMessage(
              device.fcm_token,
              accessToken,
              projectId
            )
          )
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
          { status: 500 }
        );
      }
    }
  ),
};
