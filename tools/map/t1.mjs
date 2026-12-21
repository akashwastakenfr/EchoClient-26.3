const MC_RECV = String.raw`(Minecraft\.getInstance\(\)|CLIENT|client|mc|minecraft|minecraftClient)`;
const re = new RegExp(`\\b${MC_RECV}\\.screen(?![A-Za-z0-9_$(])`, 'g');
const t = 'if (client.screen == dashboardScreen) {}';
console.log(re.test(t));
