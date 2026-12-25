
<p align="center">
<img src="https://github.com/GreemDev/meteor/blob/greteor-1.19/src/main/resources/assets/meteor-client/textures/greteor.png?raw=true" alt="meteor-client-logo" width="50%"/>
</p>

<h1 align="center">Meteor Client</h1>

<p align="center">A Minecraft Fabric Utility Mod for Minecraft 1.19.</p>

<div align="center">
    <br>
    <img src="https://img.shields.io/github/last-commit/GreemDev/meteor" alt="GitHub last commit"/>
    <img src="https://img.shields.io/github/commit-activity/w/GreemDev/meteor" alt="GitHub commit activity"/>
    <br>
    <img src="https://img.shields.io/github/languages/code-size/GreemDev/meteor" alt="GitHub code size in bytes"/>
    <img src="https://img.shields.io/endpoint?url=https://ghloc.vercel.app/api/GreemDev/meteor/badge?filter=.java$&label=lines%20of%20code&color=blue" alt="GitHub lines of code"/>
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
If you want to use my version, follow the instructions above regarding compilation.<br> 
The original developers/community should not be expected to help you if you use this. Make an issue here, if you want.<br>
*Functionality is not guaranteed!* Though it should work because I want to use it myself.<br>
**TL;DR: *do not* ask for help in their support Discord.**<br>
See the original Meteor Client README at the original repository, [here](https://github.com/MeteorDevelopment/meteor-client).
