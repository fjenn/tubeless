#!/usr/bin/env bash
# Builds the signed Tubeless apt repository (the way Google Chrome ships updates on Debian/Ubuntu) from the
# release's .deb files. Linux only (apt-utils for apt-ftparchive, gnupg).
#
#   packaging/linux/apt-repo.sh <out-dir> Tubeless-x.y.z-linux-amd64.deb Tubeless-x.y.z-linux-arm64.deb
#
# The signing key is in the gpg home (GNUPGHOME) and named by APT_GPG_KEY_ID (its fingerprint). The key is made
# once with packaging/linux/apt-key.sh; CI imports it from the APT_GPG_PRIVATE_KEY secret (.github/workflows/pages.yml, served at /apt on the GitHub Pages site).
#
# Layout (served as plain files, e.g. GitHub Pages):
#   dists/stable/{Release,InRelease,Release.gpg}, dists/stable/main/binary-{amd64,arm64}/Packages(.gz)
#   pool/main/t/tubeless/<the newest .debs only: apt needs no more, and Pages keeps files under 100 MB each>
#   tubeless-archive-keyring.gpg (+ .asc), index.html
# Each user's .deb carries the key and its postinst adds the source (fix-deb.sh with APT_REPO_URL).
set -euo pipefail
out=${1:?usage: apt-repo.sh <out-dir> <deb>...}; shift
[ $# -gt 0 ] || { echo "apt-repo: no .deb files" >&2; exit 1; }
key=${APT_GPG_KEY_ID:?APT_GPG_KEY_ID: the signing key fingerprint}
for t in apt-ftparchive dpkg-deb gpg gzip; do command -v $t >/dev/null || { echo "apt-repo: needs $t (apt-utils, gnupg)" >&2; exit 1; }; done

mkdir -p "$out"
out=$(cd "$out" && pwd)
pool="$out/pool/main/t/tubeless"
rm -rf "$out/pool" "$out/dists"
mkdir -p "$pool"
# Debian file names (<package>_<version>_<arch>.deb): apt-ftparchive --arch picks a pool's files by that suffix
for d in "$@"; do
  read -r pkg ver arch < <(dpkg-deb -f "$d" Package Version Architecture | sed 's/^[^:]*: //' | paste -sd' ' -)
  cp "$d" "$pool/${pkg}_${ver}_${arch}.deb"
done

cd "$out"
for arch in amd64 arm64; do
  dir="dists/stable/main/binary-$arch"
  mkdir -p "$dir"
  apt-ftparchive --arch "$arch" packages pool > "$dir/Packages"
  [ -s "$dir/Packages" ] || { echo "apt-repo: no $arch package in the pool" >&2; exit 1; }
  gzip -9kf "$dir/Packages"
done
apt-ftparchive \
  -o APT::FTPArchive::Release::Origin=Tubeless -o APT::FTPArchive::Release::Label=Tubeless \
  -o APT::FTPArchive::Release::Suite=stable -o APT::FTPArchive::Release::Codename=stable \
  -o APT::FTPArchive::Release::Architectures="amd64 arm64" -o APT::FTPArchive::Release::Components=main \
  -o APT::FTPArchive::Release::Description="Tubeless" \
  release dists/stable > "$out/Release.tmp"
mv "$out/Release.tmp" dists/stable/Release
gpg --batch --yes --local-user "$key" --digest-algo SHA512 --clearsign -o dists/stable/InRelease dists/stable/Release
gpg --batch --yes --local-user "$key" --digest-algo SHA512 -abs -o dists/stable/Release.gpg dists/stable/Release
gpg --batch --yes --export "$key" > tubeless-archive-keyring.gpg
gpg --batch --yes --armor --export "$key" > tubeless-archive-keyring.asc
# GitHub Pages: serve the files as they are
touch .nojekyll
url=${APT_REPO_URL:-<this address>}
cat > index.html <<EOF
<!doctype html><meta charset="utf-8"><title>Tubeless apt repository</title>
<h1>Tubeless apt repository</h1>
<p>The Tubeless .deb adds this source itself. By hand:</p>
<pre>sudo curl -fsSLo /usr/share/keyrings/tubeless-archive-keyring.gpg $url/tubeless-archive-keyring.gpg
echo "deb [arch=\$(dpkg --print-architecture) signed-by=/usr/share/keyrings/tubeless-archive-keyring.gpg] $url stable main" | sudo tee /etc/apt/sources.list.d/tubeless.list
sudo apt update && sudo apt install tubeless</pre>
EOF
gpg --batch --verify dists/stable/InRelease >/dev/null 2>&1 || { echo "apt-repo: InRelease does not verify" >&2; exit 1; }
find "$out" -type f | sed "s|$out/||" | sort
