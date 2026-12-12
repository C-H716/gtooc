var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');

// dev33 的进阶装配线控制器以混淆类名加载；该名称已按 GTOCore 26.11.10 生产 JAR 核对。
var ADVANCED_ASSEMBLY_LINE = 'com/gtocore/\u3164\u08f5\u08e3\u08f8';

function applyAssemblyLineOrderGuards(method) {
    var nodes = method.instructions.toArray();
    var itemReads = 0;
    var fluidReads = 0;
    for (var i = 0; i < nodes.length; i++) {
        var node = nodes[i];
        if (node.getOpcode() !== Opcodes.GETFIELD ||
            node.owner !== 'com/gregtechceu/gtceu/config/ConfigHolder$MachineConfigs' ||
            node.desc !== 'Z' ||
            (node.name !== 'orderedAssemblyLineItems' && node.name !== 'orderedAssemblyLineFluids')) {
            continue;
        }
        var hook = new InsnList();
        hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
        hook.add(ASMAPI.buildMethodCall(
            'com/gtooc/common/machine/multiblock/AssemblyLinePatternBufferSupport',
            'orderedFor',
            '(ZLcom/gregtechceu/gtceu/api/machine/multiblock/MultiblockControllerMachine;)Z',
            ASMAPI.MethodType.STATIC
        ));
        method.instructions.insert(node, hook);
        if (node.name === 'orderedAssemblyLineItems') {
            itemReads++;
        } else {
            fluidReads++;
        }
    }
    // 每个方法只允许出现一次物品读取和一次流体读取；布局变化时终止转换，避免静默失效。
    if (itemReads !== 1 || fluidReads !== 1) {
        throw new Error('gtooc: assembly-line ordered input anchor mismatch for ' + method.name +
            ': items=' + itemReads + ', fluids=' + fluidReads);
    }
    method.maxStack = Math.max(method.maxStack, 2);
    ASMAPI.log('INFO', 'gtooc: applied ME pattern-buffer order bypass: ' +
        method.name + ', items=' + itemReads + ', fluids=' + fluidReads);
    return method;
}

function initializeCoreMod() {
    return {
        'gtooc_assembly_line_order_match': {
            'target': {
                'type': 'METHOD',
                'class': 'com.gregtechceu.gtceu.common.machine.multiblock.electric.AssemblyLineMachine',
                'methodName': 'matchRecipe',
                'methodDesc': '(Lcom/gregtechceu/gtceu/api/recipe/handler/RecipeHandlerUnit;' +
                    'Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;)Z'
            },
            'transformer': function(method) {
                return applyAssemblyLineOrderGuards(method);
            }
        },
        'gtooc_assembly_line_order_consume': {
            'target': {
                'type': 'METHOD',
                'class': 'com.gregtechceu.gtceu.common.machine.multiblock.electric.AssemblyLineMachine',
                'methodName': 'handleRecipeInput',
                'methodDesc': '(Lcom/gregtechceu/gtceu/api/recipe/handler/RecipeHandlerUnit;' +
                    'Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;)Z'
            },
            'transformer': function(method) {
                return applyAssemblyLineOrderGuards(method);
            }
        },
        'gtooc_advanced_assembly_line_order_match': {
            'target': {
                'type': 'METHOD',
                'class': ADVANCED_ASSEMBLY_LINE.replace(/\//g, '.'),
                'methodName': 'matchRecipeInput',
                'methodDesc': '(Lcom/gregtechceu/gtceu/api/recipe/handler/RecipeHandlerUnit;' +
                    'Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;)Z'
            },
            'transformer': function(method) {
                return applyAssemblyLineOrderGuards(method);
            }
        },
        'gtooc_advanced_assembly_line_order_consume': {
            'target': {
                'type': 'METHOD',
                'class': ADVANCED_ASSEMBLY_LINE.replace(/\//g, '.'),
                'methodName': 'handleRecipeInput',
                'methodDesc': '(Lcom/gregtechceu/gtceu/api/recipe/handler/RecipeHandlerUnit;' +
                    'Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;)Z'
            },
            'transformer': function(method) {
                return applyAssemblyLineOrderGuards(method);
            }
        }
    };
}
