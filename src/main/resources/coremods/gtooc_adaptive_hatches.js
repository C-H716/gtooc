var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');

var MACHINE = 'com/gregtechceu/gtceu/api/machine/feature/IRecipeLogicMachine';
var FIND_DESC = '(Lcom/gregtechceu/gtceu/api/recipe/GTRecipeType;Ljava/util/function/BiPredicate;Lcom/gregtechceu/gtceu/api/recipe/GTRecipeDefinition;)Z';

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

function installAdaptiveRecipes(method) {
    var nodes = method.instructions.toArray();
    var registered = false;
    for (var i = 0; i < nodes.length; i++) {
        var node = nodes[i];
        if (node.getOpcode() === Opcodes.INVOKESTATIC
            && node.owner === 'com/gregtechceu/gtceu/data/recipe/misc/RecyclingRecipes'
            && node.name === 'init' && node.desc === '()V') {
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/SpaceElevatorRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            registered = true;
        }
        if (node.getOpcode() === Opcodes.RETURN) {
            if (!registered) throw new Error('gtooc: space elevator recipe registration anchor not found');
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/AdaptiveHatchRecipes', 'install', '()V', ASMAPI.MethodType.STATIC));
            ASMAPI.log('INFO', 'gtooc: added adaptive recipe registration after GTO data initialization');
            return method;
        }
    }
    throw new Error('gtooc: return was not found in Data.commonInit()V');
}

function prepareAdaptiveRecipeIndex(method) {
    var before = new InsnList();
    before.add(new VarInsnNode(Opcodes.ALOAD, 0));
    before.add(ASMAPI.buildMethodCall('com/gtooc/data/recipe/AdaptiveHatchRecipes', 'prepareSearchIndex',
        '(Lcom/gregtechceu/gtceu/api/recipe/GTRecipeType;)V', ASMAPI.MethodType.STATIC));
    method.instructions.insert(before);
    ASMAPI.log('INFO', 'gtooc: restored adaptive recipes before GTOLib search index creation');
    return method;
}

function fallbackAdaptiveRecipes(method) {
    var nodes = method.instructions.toArray();
    for (var i = 0; i < nodes.length; i++) {
        var node = nodes[i];
        if (node.getOpcode() === Opcodes.INVOKEINTERFACE
            && node.owner === MACHINE
            && node.name === 'findRecipe'
            && node.desc === FIND_DESC) {
            method.instructions.set(node, ASMAPI.buildMethodCall('com/gtooc/data/recipe/AdaptiveHatchRecipes', 'findRecipe',
                '(L' + MACHINE + ';' + FIND_DESC.substring(1), ASMAPI.MethodType.STATIC));
            ASMAPI.log('INFO', 'gtooc: added adaptive recipe fallback to RecipeLogic');
            return method;
        }
    }
    throw new Error('gtooc: IRecipeLogicMachine.findRecipe() call was not found in RecipeLogic.findAndHandleRecipe()');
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
        'transformer': installAdaptiveRecipes
    },
    'prepare_adaptive_hatch_search_index': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gregtechceu.gtceu.api.recipe.GTRecipeType',
            'methodName': 'initDB',
            'methodDesc': '()V'
        },
        'transformer': prepareAdaptiveRecipeIndex
    },
    'adaptive_hatch_recipe_fallback': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gregtechceu.gtceu.api.machine.trait.RecipeLogic',
            'methodName': 'findAndHandleRecipe',
            'methodDesc': '()Z'
        },
        'transformer': fallbackAdaptiveRecipes
    }
};

function initializeCoreMod() {
    return COREMOD;
}
