
<p align="center">
<img src="https://meteorclient.com/icon.png" alt="meteor-client-logo" width="50%"/>
</p>

<h1 align="center">Meteor Client</h1>

<p align="center">A Minecraft Fabric Utility Mod for Minecraft 1.19.</p>

<div align="center">
    <br>
    <img src="https://img.shields.io/github/last-commit/GreemDev/meteor" alt="GitHub last commit"/>
    <img src="https://img.shields.io/github/commit-activity/w/GreemDev/meteor" alt="GitHub commit activity"/>
    <br>
    <img src="https://img.shields.io/github/languages/code-size/GreemDev/meteor" alt="GitHub code size in bytes"/>
    <img src="https://tokei.rs/b1/github/GreemDev/meteor" alt="GitHub lines of code"/>
</div>

## Building
- Clone this repository
- Run `./gradlew build`

If you want to make your own changes, use IntelliJ 2023.3.8:
- macOS (Apple Silicon): [ideaIC-2023.3.8-aarch64.dmg](https://download.jetbrains.com/idea/ideaIC-2023.3.8-aarch64.dmg)
- macOS (Intel): [ideaIC-2023.3.8.dmg](https://download.jetbrains.com/idea/ideaIC-2023.3.8-aarch64.dmg)
- Linux (x64): [ideaIC-2023.3.8.tar.gz](https://download.jetbrains.com/idea/ideaIC-2023.3.8.tar.gz)
- Linux (arm64): [ideaIC-2023.3.8-aarch64.tar.gz](https://download.jetbrains.com/idea/ideaIC-2023.3.8-aarch64.tar.gz)
- Windows (x64): [ideaIC-2023.3.8.exe](https://download.jetbrains.com/idea/ideaIC-2023.3.8.exe)
- Windows (arm64): [ideaIC-2023.3.8-aarch64.exe](https://download.jetbrains.com/idea/ideaIC-2023.3.8-aarch64.exe)
- Windows (x64, .zip): [ideaIC-2023.3.8.win.zip](https://download.jetbrains.com/idea/ideaIC-2023.3.8.win.zip)

An older version is required because I use context receivers in Kotlin, which was experimental in 1.7.22, 
but was removed and reintroduced as a slightly different feature; and the modern IJ Kotlin plugin just does *not* handle it properly.

Additionally, I must list the download links myself because the official website that hosts these same links redirects you to the main IJ product page after a few seconds. ([more info](https://gist.github.com/GreemDev/921e9fad665953c9c0c316a5d2f77e27))

## Installation
Follow the guide on the official Meteor Client website, [here](https://meteorclient.com/installation).

### I am not the original creator of this client.
All credit goes to the original developers and to the creators of the APIs it leverages.<br>
I am merely making my own changes due to the fact that Meteor no longer supports 1.19 natively.<br>
There will be no downloadable versions of the mod ready-to-use.<br>
If you want to use my version, follow the instructions above regarding compilation.<br> 
Support for this version will not be offered, and the original developers/community likely won't either because it's not their version of the client.<br>
*Functionality is not guaranteed!* Though it should work because I want to use it myself.<br>
**TL;DR: *do not* ask for help in their support Discord, or my own.**<br>
See the original Meteor Client README at the original repository, [here](https://github.com/MeteorDevelopment/meteor-client).
