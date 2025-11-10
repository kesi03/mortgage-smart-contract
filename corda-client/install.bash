install_corda_cli(){
  # Set version and download URL
VERSION=5.2.1.0
URL="https://github.com/corda/corda-runtime-os/releases/download/release-$VERSION/corda-cli-installer-$VERSION.zip"

rm -rf corda-cli-installer-$VERSION
rm -rf corda-cli-installer-$VERSION.zip

script_path=$(pwd)

# Using wget
wget $URL -O corda-cli-installer-$VERSION.zip

unzip corda-cli-installer-$VERSION.zip -d corda-cli-installer-$VERSION

# Remove any previous CLI installation
rm -rf ~/.corda/cli

cd corda-cli-installer-$VERSION

# Make sure the installer is executable
chmod +x install.sh

# Run the installer with explicit target directory
./install.sh --install-dir ~/.corda/cli

# Add to PATH if not already present
if ! echo "$PATH" | grep -q "$HOME/.corda/cli"; then
  echo 'export PATH="$HOME/.corda/cli:$PATH"' >> ~/.bashrc
  export PATH="$HOME/.corda/cli:$PATH"
  echo 'alias corda-cli="$HOME/.corda/cli/corda-cli.sh"' >> ~/.bashrc
fi

source ~/.bashrc

cd $script_path

rm -rf corda-cli-installer-$VERSION
rm -rf corda-cli-installer-$VERSION.zip

echo "✅ Installation complete. Please run: source ~/.bashrc"

}

install_corda_cli