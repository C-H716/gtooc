var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var FrameNode = Java.type('org.objectweb.asm.tree.FrameNode');
var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');
var MethodNode = Java.type('org.objectweb.asm.tree.MethodNode');
var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');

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

function registerRecipeTypes(method) {
    var nodes = method.instructions.toArray();
    for (var i = 1; i < nodes.length; i++) {
        var node = nodes[i];
        var registry = nodes[i - 1];
        if (node.getOpcode() === Opcodes.INVOKEVIRTUAL
            && node.owner === 'com/gregtechceu/gtceu/api/registry/GTRegistry$RL'
            && node.name === 'freeze' && node.desc === '()V'
            && registry.getOpcode() === Opcodes.GETSTATIC
            && registry.owner === 'com/gregtechceu/gtceu/api/registry/GTRegistries'
            && registry.name === 'RECIPE_TYPES') {
            // GTOLib 的附属模组列表仅包含原生附属模组，配方类型须在注册表冻结前登记。
            method.instructions.insertBefore(registry, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/GTOOCRecipeTypes', 'register', '()V', ASMAPI.MethodType.STATIC));
            return method;
        }
    }
    throw new Error('gtooc: recipe type registry freeze anchor was not found in GTRecipeTypes.init()V');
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
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/MineralLiberationFlotationRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/LanthanideRefiningRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/ArcanicAstrographRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/UltrapureWaterGeneratorRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/LightningSpireRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/BiologicalSimulationRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/EyeOfWoodRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            // 在 GTOLib 重建配方表前登记，确保附属配方参与原生索引构建。
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/AdaptiveHatchRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/VacuumCoverRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/WirelessEnergyTerminalRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            method.instructions.insertBefore(node, ASMAPI.buildMethodCall(
                'com/gtooc/data/recipe/SuperParallelHatchRecipes', 'register', '()V', ASMAPI.MethodType.STATIC));
            return method;
        }
    }
    throw new Error('gtooc: recipe registration anchor was not found in Data.commonInit()V');
}

function applyAdaptiveMaintenanceGravity(method) {
    var nativeCheck = new LabelNode();
    var check = new InsnList();
    // 仅含自适配维护仓的已成型控制器同时满足两档重力条件。
    check.add(new VarInsnNode(Opcodes.ALOAD, 1));
    check.add(ASMAPI.buildMethodCall(
        'com/gtooc/common/machine/multiblock/part/AdaptiveMaintenanceHatchMachine', 'satisfiesGravity',
        '(Lcom/gregtechceu/gtceu/api/recipe/handler/IRecipeHandlerHolder;)Z', ASMAPI.MethodType.STATIC));
    check.add(new JumpInsnNode(Opcodes.IFEQ, nativeCheck));
    check.add(new InsnNode(Opcodes.ICONST_1));
    check.add(new InsnNode(Opcodes.IRETURN));
    check.add(nativeCheck);
    check.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
    method.instructions.insert(check);
    ASMAPI.log('INFO', 'gtooc: installed adaptive maintenance hatch gravity support');
    return method;
}

function addThreadModifierBudget(controller) {
    var methods = controller.methods.toArray();
    for (var i = 0; i < methods.length; i++) {
        if (methods[i].name === 'getThread' && methods[i].desc === '()I') {
            throw new Error('gtooc: WorkableMultiblockMachine already declares getThread()I');
        }
    }
    // 配方控制器继承此方法后仍可覆写线程预算。Forge 转换时 GTOLib 接口的方法体尚未装载。
    var method = new MethodNode(Opcodes.ACC_PUBLIC, 'getThread', '()I', null, null);
    method.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
    method.instructions.add(ASMAPI.buildMethodCall(
        'com/gtooc/common/machine/multiblock/space/ThreadModifierPartMachine', 'getThreadBudget',
        '(Lcom/gregtechceu/gtceu/api/machine/multiblock/WorkableMultiblockMachine;)I', ASMAPI.MethodType.STATIC));
    method.instructions.add(new InsnNode(Opcodes.IRETURN));
    method.maxLocals = 1;
    method.maxStack = 1;
    controller.methods.add(method);
    ASMAPI.log('INFO', 'gtooc: installed thread modifier budget on workable multiblocks');
    return controller;
}

function wrapIntegralFrameworkPredicate(method) {
    var nodes = method.instructions.toArray();
    var count = 0;
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].getOpcode() === Opcodes.ARETURN) {
            // 结构谓词在返回前经过适配层，以读取自适配整体框架的终端等级。
            method.instructions.insertBefore(nodes[i], ASMAPI.buildMethodCall(
                'com/gtooc/common/machine/multiblock/part/AdaptiveIntegralFrameworkPredicate', 'extend',
                '(Lcom/gregtechceu/gtceu/api/pattern/TraceabilityPredicate;)'
                    + 'Lcom/gregtechceu/gtceu/api/pattern/TraceabilityPredicate;',
                ASMAPI.MethodType.STATIC));
            count++;
        }
    }
    if (count !== 1) {
        throw new Error('gtooc: expected one return in GTOPredicates.integralFramework(), found ' + count);
    }
    ASMAPI.log('INFO', 'gtooc: installed adaptive integral framework structure predicate');
    return method;
}

function augmentLampSupplyCounts(method) {
    var nodes = method.instructions.toArray();
    var count = 0;
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].getOpcode() !== Opcodes.RETURN) {
            continue;
        }
        method.instructions.insertBefore(nodes[i], new VarInsnNode(Opcodes.ALOAD, 0));
        method.instructions.insertBefore(nodes[i], new VarInsnNode(Opcodes.ALOAD, 1));
        method.instructions.insertBefore(nodes[i], new VarInsnNode(Opcodes.ALOAD, 2));
        method.instructions.insertBefore(nodes[i], ASMAPI.buildMethodCall(
            'com/gtooc/common/machine/multiblockpro/LampSupplySupport', 'countConfiguredLamps',
            '(Lcom/gregtechceu/gtceu/api/machine/multiblockpro/PlayerSupply;'
                + 'Lit/unimi/dsi/fastutil/objects/Reference2LongOpenHashMap;Ljava/lang/Iterable;)V',
            ASMAPI.MethodType.STATIC));
        count++;
    }
    if (count !== 1) {
        throw new Error('gtooc: expected one return in PlayerSupply.countNetwork, found ' + count);
    }
    ASMAPI.log('INFO', 'gtooc: installed configured lamp counting for AE player supply');
    return method;
}

function completeLampSupplyTake(method) {
    var nodes = method.instructions.toArray();
    var count = 0;
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].getOpcode() !== Opcodes.ARETURN) {
            continue;
        }
        method.instructions.insertBefore(nodes[i], new VarInsnNode(Opcodes.ALOAD, 0));
        method.instructions.insertBefore(nodes[i], new VarInsnNode(Opcodes.ALOAD, 1));
        method.instructions.insertBefore(nodes[i], ASMAPI.buildMethodCall(
            'com/gtooc/common/machine/multiblockpro/LampSupplySupport', 'completeTake',
            '(Lnet/minecraft/world/item/ItemStack;'
                + 'Lcom/gregtechceu/gtceu/api/machine/multiblockpro/PlayerSupply;'
                + 'Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStack;',
            ASMAPI.MethodType.STATIC));
        count++;
    }
    if (count !== 1) {
        throw new Error('gtooc: expected one return in PlayerSupply.take, found ' + count);
    }
    ASMAPI.log('INFO', 'gtooc: installed configured lamp extraction for AE player supply');
    return method;
}

function scaleResearchStationRecipes(method) {
    var nodes = method.instructions.toArray();
    var count = 0;
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].getOpcode() !== Opcodes.RETURN) {
            continue;
        }
        method.instructions.insertBefore(nodes[i], ASMAPI.buildMethodCall(
            'com/gtooc/common/recipe/RecipeDurationRules', 'scaleAllResearchStationRecipes', '()V',
            ASMAPI.MethodType.STATIC));
        count++;
    }
    if (count === 0) {
        throw new Error('gtooc: expected a return in Data.commonInit()V for research station scaling');
    }
    ASMAPI.log('INFO', 'gtooc: installed research station duration scaling');
    return method;
}

var COREMOD = {
    'register_gtooc_recipe_types': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gregtechceu.gtceu.common.data.GTRecipeTypes',
            'methodName': 'init',
            'methodDesc': '()V'
        },
        'transformer': registerRecipeTypes
    },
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
    },
    'scale_research_station_recipes': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.data.Data',
            'methodName': 'commonInit',
            'methodDesc': '()V'
        },
        'transformer': scaleResearchStationRecipes
    },
    'apply_adaptive_maintenance_gravity': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.common.recipe.condition.GravityCondition',
            'methodName': 'testCondition',
            'methodDesc': '(Lcom/gregtechceu/gtceu/api/recipe/handler/IRecipeHandlerHolder;'
                + 'Lcom/gregtechceu/gtceu/api/recipe/handler/RecipeHandlerUnit;'
                + 'Lcom/gregtechceu/gtceu/api/recipe/GTRecipeDefinition;)Z'
        },
        'transformer': applyAdaptiveMaintenanceGravity
    },
    'add_thread_modifier_budget': {
        'target': {
            'type': 'CLASS',
            'name': 'com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine'
        },
        'transformer': addThreadModifierBudget
    },
    'wrap_integral_framework_predicate': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.api.pattern.GTOPredicates',
            'methodName': 'integralFramework',
            'methodDesc': '()Lcom/gregtechceu/gtceu/api/pattern/TraceabilityPredicate;'
        },
        'transformer': wrapIntegralFrameworkPredicate
    },
    'count_configured_lamp_supply': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gregtechceu.gtceu.api.machine.multiblockpro.PlayerSupply',
            'methodName': 'countNetwork',
            'methodDesc': '(Lit/unimi/dsi/fastutil/objects/Reference2LongOpenHashMap;'
                + 'Ljava/lang/Iterable;)V'
        },
        'transformer': augmentLampSupplyCounts
    },
    'complete_configured_lamp_take': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gregtechceu.gtceu.api.machine.multiblockpro.PlayerSupply',
            'methodName': 'take',
            'methodDesc': '(Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/ItemStack;'
        },
        'transformer': completeLampSupplyTake
    }
};

function initializeCoreMod() {
    return COREMOD;
}
