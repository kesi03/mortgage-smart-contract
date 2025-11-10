#!/bin/bash

# Clean up any previous clone
rm -rf corda-runtime-os

# Save current directory
script_path=$(pwd)

# Clone the repo
git clone https://github.com/corda/corda-runtime-os.git

# Navigate to the chart directory
cd corda-runtime-os/charts/corda

# Build Helm dependencies
helm dependency build

# Return to original directory
cd "$script_path"

# Install the chart using values.yaml
helm install corda-runtime corda-runtime-os/charts/corda -f values.yaml

# Clean up
rm -rf corda-runtime-os