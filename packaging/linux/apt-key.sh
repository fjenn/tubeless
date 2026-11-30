#!/usr/bin/env bash
# Makes the apt repository's signing key once (packaging/linux/apt-repo.sh signs with it). The private key never
# goes in git: it stays in ~/.config/tubeless/apt-gnupg (its own gpg home, not your keyring) and goes to CI as
# the APT_GPG_PRIVATE_KEY secret. The public key is written to packaging/linux/apt/tubeless-archive-keyring.gpg,
# which each .deb carries (fix-deb.sh).
#
#   packaging/linux/apt-key.sh            (needs gpg; e.g. brew install gnupg, or run it in a Debian container)
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
home=${APT_GNUPGHOME:-$HOME/.config/tubeless/apt-gnupg}
mkdir -p "$home"; chmod 700 "$home"
export GNUPGHOME="$home"
if ! gpg --batch --list-secret-keys 2>/dev/null | grep -q 'Tubeless apt'; then
  # no passphrase: CI signs unattended; the key file itself is the secret
  gpg --batch --pinentry-mode loopback --passphrase '' \
    --quick-generate-key "Tubeless apt repository <tubeless@users.noreply.github.com>" rsa4096 sign 5y
fi
fpr=$(gpg --batch --with-colons --list-secret-keys 'Tubeless apt' | awk -F: '/^fpr/ { print $10; exit }')
mkdir -p "$here/apt"
gpg --batch --yes --export "$fpr" > "$here/apt/tubeless-archive-keyring.gpg"
gpg --batch --yes --armor --export-secret-keys "$fpr" > "$home/private-key.asc"
chmod 600 "$home/private-key.asc"
echo "key $fpr"
echo "public:  $here/apt/tubeless-archive-keyring.gpg (commit it)"
echo "private: $home/private-key.asc  → gh secret set APT_GPG_PRIVATE_KEY < $home/private-key.asc"
echo "         and gh variable set APT_GPG_KEY_ID --body $fpr"
