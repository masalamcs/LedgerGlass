# Committee deployment

The packaged stack runs Spring Boot and persistent MySQL on a Docker host. The login page intentionally fills in all four demo accounts, including Admin. Limit access to the evaluation committee. Anyone with access to the demo can edit its shared fictional records.

## Prepare an isolated host

Use a Linux host with Docker Engine, the Compose plugin, and an existing authenticated HTTPS gateway. Keep the database and application ports off the public network. Use a separate, empty project directory on that host with the source, Dockerfile and compose.yaml. Do not transfer a personal database, an existing .env or an import directory.

Run the following only on the new host, from the project root. If the host already has an .env, keep it and reuse its credentials. Changing them alone will not change the password in an existing database volume.

```sh
set -eu
umask 077
if [ ! -e .env ]; then
  app_secret=$(openssl rand -hex 32)
  root_secret=$(openssl rand -hex 32)
  printf 'DB_PASSWORD=%s\nROOT_PASSWORD=%s\n' "$app_secret" "$root_secret" > .env
fi
mkdir -p import
docker compose up --build -d
docker compose ps
curl --retry 24 --retry-delay 5 --retry-connrefused -fsS http://127.0.0.1:8080/login >/dev/null
```

Check startup logs with `docker compose logs --tail=100` if needed. Keep the .env outside Git and retain the database volume when restarting.

## Connect the committee URL

1. Configure the host's HTTPS gateway to allow only committee and team identities. Use an identity session separate from the application's Authorization header.
2. Route the entire dedicated hostname to http://127.0.0.1:8080 on that host. Preserve the Authorization header and all paths, including /api/. A subfolder will break root-relative links.
3. Open a private browser window outside the host. Verify an unauthorized visitor cannot reach the app. Sign in through the gateway as an approved reviewer and confirm that /login opens.
4. Follow the README walkthrough, refresh and verify saved changes. Sign out between roles. A logout invalidates other sessions for the same demo account, so designate one person to lead the live walkthrough.
5. Use the included offline QR tool with the tested HTTPS login URL. Scan both codes from a second device before printing. Keep a local copy available for unreliable Wi-Fi.
6. After evaluation, remove the gateway route and run `docker compose down`. This retains the named MySQL volume. Do not add -v if you need the records.

## Publish the executable

The initial release commit triggers publication once. To retry a failed build before a release exists, use the manual **Publish LedgerGlass 1.0.0** workflow under GitHub Actions. It builds from that commit, runs the Maven core checks, then creates v1.0.0 with a JAR and checksum. Repository policy must allow the workflow to create a release. An existing release is never overwritten. Each build can produce a different checksum. Use the checksum paired with the JAR you downloaded.

To publish manually instead, create a release at the matching source commit, use docs/RELEASE.md as its notes and attach both files from dist. Only use one publication method.
