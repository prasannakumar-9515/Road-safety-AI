const { getDefaultConfig } = require('expo/metro-config');
const path = require('path');
const fs = require('fs');

const config = getDefaultConfig(__dirname);

// Custom resolver to handle directory index resolution for react-native-web on Windows using metro-resolver
config.resolver.resolveRequest = (context, moduleName, platform) => {
    const metroResolver = require('metro-resolver');
    if (context.originModulePath.includes('react-native-web') && moduleName.startsWith('.')) {
        const resolvedPath = path.resolve(path.dirname(context.originModulePath), moduleName);
        const indexFile = path.join(resolvedPath, 'index.js');
        if (fs.existsSync(indexFile)) {
            return metroResolver.resolve(context, indexFile, platform);
        }
    }
    return metroResolver.resolve(context, moduleName, platform);
};

module.exports = config;
