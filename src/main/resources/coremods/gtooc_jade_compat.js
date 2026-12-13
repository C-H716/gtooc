var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');

function registerAdaptiveHatchJadeProviders(method) {
    method.instructions.insert(ASMAPI.buildMethodCall(
        'com/gtooc/compat/jade/GTOOCJadePlugin', 'registerBeforeSort', '()V', ASMAPI.MethodType.STATIC));
    ASMAPI.log('INFO', 'gtooc: registered adaptive hatch Jade providers before native sorting');
    return method;
}

var COREMOD = {
    'gtooc_jade_plugin_registration': {
        'target': {
            'type': 'METHOD',
            'class': 'snownee.jade.Jade',
            'methodName': 'loadComplete',
            'methodDesc': '()V'
        },
        'transformer': registerAdaptiveHatchJadeProviders
    }
};

function initializeCoreMod() {
    return COREMOD;
}
