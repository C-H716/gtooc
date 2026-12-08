var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');

function initializeAdaptiveHatches(method) {
    var nodes = method.instructions.toArray();
    var count = 0;
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].getOpcode() === Opcodes.RETURN) {
            method.instructions.insertBefore(nodes[i], ASMAPI.buildMethodCall(
                'com/gtooc/common/data/GTOOCMachines', 'register', '()V', ASMAPI.MethodType.STATIC));
            count++;
        }
    }
    if (count !== 1) {
        throw new Error('gtooc: expected one return in GTOMachines.<clinit>()V, found ' + count);
    }
    ASMAPI.log('INFO', 'gtooc: registered adaptive hatches during GTOMachines initialization');
    return method;
}

function registerRecipes(method) {
    var nodes = method.instructions.toArray();
    for (var i = 0; i < nodes.length; i++) {
        var node = nodes[i];
        if (node.getOpcode() === Opcodes.INVOKESTATIC
            && node.owner === 'com/gregtechceu/gtceu/data/recipe/misc/RecyclingRecipes'
            && node.name === 'init' && node.desc === '()V') {
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/SpaceElevatorRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            // 在 GTOLib 重建配方表前登记，确保附属配方参与原生索引构建。
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/AdaptiveHatchRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            return method;
        }
    }
    throw new Error('gtooc: recipe registration anchor was not found in Data.commonInit()V');
}

var COREMOD = {
    'initialize_adaptive_hatches': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.common.data.GTOMachines',
            'methodName': '<clinit>',
            'methodDesc': '()V'
        },
        'transformer': initializeAdaptiveHatches
    },
    'install_adaptive_hatch_recipes': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.data.Data',
            'methodName': 'commonInit',
            'methodDesc': '()V'
        },
        'transformer': registerRecipes
    }
};

function initializeCoreMod() {
    return COREMOD;
}
