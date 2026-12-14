package mkn.snordy.nexus.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientProvider {

    private const val SUPABASE_URL =" https://vkhscvtnugaovnrnmnrk.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_n5YRbGWIOEUC8mxYsL4sww_1I0xhmTs"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Functions)
    }
}