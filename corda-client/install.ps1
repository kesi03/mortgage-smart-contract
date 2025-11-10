function Install-CordaCli {
    # Set version and download URL
    $version = "5.2.1.0"
    $url = "https://github.com/corda/corda-runtime-os/releases/download/release-$version/corda-cli-installer-$version.zip"

    # Define paths
    $scriptPath = Get-Location
    $zipPath = "$env:USERPROFILE\Downloads\corda-cli-installer-$version.zip"
    $extractPath = "$env:USERPROFILE\Downloads\corda-cli-installer-$version"
    $installPath = "$env:USERPROFILE\.corda\cli"

    # Clean up any previous files
    Remove-Item -Recurse -Force $zipPath -ErrorAction SilentlyContinue
    Remove-Item -Recurse -Force $extractPath -ErrorAction SilentlyContinue
    Remove-Item -Recurse -Force $installPath -ErrorAction SilentlyContinue

    # Download the installer
    Invoke-WebRequest -Uri $url -OutFile $zipPath

    # Unzip the installer
    Expand-Archive -Path $zipPath -DestinationPath $extractPath -Force
    Set-Location $extractPath

    # Run the installer
    $installer = Join-Path $extractPath "install.ps1"
    if (Test-Path $installer) {
        & $installer --install-dir $installPath
    } else {
        Write-Error "Installer script not found at $installer"
        return
    }

    # Add to PATH if not already present
    $profilePath = "$env:USERPROFILE\Documents\WindowsPowerShell\Microsoft.PowerShell_profile.ps1"
    if (-not (Test-Path $profilePath)) {
        New-Item -ItemType File -Path $profilePath -Force | Out-Null
    }

    $pathLine = "`$env:Path += `";$installPath`""
    $aliasLine = "Set-Alias corda-cli `"$installPath\corda-cli.sh`""

    if (-not (Select-String -Path $profilePath -Pattern $installPath -Quiet)) {
        Add-Content -Path $profilePath -Value $pathLine
        Add-Content -Path $profilePath -Value $aliasLine
        Write-Host "✅ PATH and alias added to PowerShell profile. Please restart your terminal."
    }

    # Return to original directory and clean up
    Set-Location $scriptPath
    Remove-Item -Recurse -Force $zipPath, $extractPath

    # Verify installation
    Write-Host "✅ Installation complete. Run 'corda-cli --version' after restarting PowerShell."
}

Install-CordaCli