# H.K AGRO CHEMICAL — Owner Panel Setup
The public website is for farmers. The owner dashboard is at /admin.html and requires Supabase Auth plus an allow-listed owner UID. A page URL alone does not grant access.

## One-time setup (free Supabase tier)
1. Create a project at https://supabase.com/dashboard (choose the free plan).
2. In SQL Editor, open and run the complete contents of `supabase/owner-dashboard.sql`.
3. In Authentication > Users, create your own user with your email and a strong password. Confirm the email if requested.
4. Copy that user's UUID. In SQL Editor run:
   `insert into public.hk_admins(user_id) values ('YOUR-USER-UUID');`
   Replace the example with your actual UUID.
5. Open Project Settings > API. Copy the Project URL and anon/public key (NOT service_role).
6. Open the published site followed by `/admin.html`. Enter Project URL and anon/public key, save, then sign in with your owner email/password.

## Security
- Never put a service_role key or database password in HTML, GitHub, or chat.
- Only the UID explicitly inserted into hk_admins can read farmer records and usage events.
- Farmers can submit consented records, but public visitors cannot read them.
- Usage events are opt-in only. Do not enable hidden device/location tracking.

## Current limitations
This first dashboard build provides secure login and displays records in the Supabase tables. The public website registration form and Android app do not yet automatically write records into those tables. Until that integration is added, existing app enquiries continue to be sent only when the farmer deliberately shares them via WhatsApp. Website hosting must also be enabled in GitHub Pages settings (Source: GitHub Actions).
