/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

import { getMcVersion } from "./mc_version.js"

const buildNumber = process.argv[2];
const branch = process.argv[3];
const compareUrl = process.argv[4];
const success = process.argv[5] === "true";

const mcVersion = await getMcVersion();

function sendDiscordWebhook() {
    fetch(compareUrl)
        .then(res => res.json())
        .then(async res => {
            let description = "";

            description += "**Branch:** " + branch;
            description += "\n**Status:** " + (success ? "success" : "failure");

            let changes = "\n\n**Changes:**";
            let hasChanges = false;
            for (let i in res.commits) {
                let commit = res.commits[i];
                let commitTitle = commit.commit.message;
                if (commitTitle.includes("\n")) {
                    commitTitle = commit.commit.message.split("\n", 1)[0]
                }

                changes += "\n- [`" + commit.sha.substring(0, 7) + "`](" + commit.html_url + ") *" + commitTitle + "*";
                hasChanges = true;
            }
            if (hasChanges) description += changes;

            const webhook = {
                username: "Builds",
                avatar_url: "https://raw.githubusercontent.com/GreemDev/meteor/refs/heads/greteor-26.4/src/main/resources/assets/meteor-client/textures/greteor.png",
                embeds: [
                    {
                        title: "Greteor Client for " + mcVersion + ", build #" + buildNumber,
                        description: description,
                        url: success ? "https://meteor.greemdev.net/api/download" : null,
                        color: success ? 2672680 : 13117480
                    }
                ]
            };

            await fetch(process.env.DISCORD_WEBHOOK, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(webhook)
            });
        });
}

if (success) {
    await fetch("https://meteor.greemdev.net/api/recheckMaven", {
        method: "POST",
        headers: {
            "Authorization": process.env.SERVER_TOKEN
        }
    });
}

sendDiscordWebhook()
