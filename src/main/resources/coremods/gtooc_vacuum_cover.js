var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var FieldInsnNode = Java.type('org.objectweb.asm.tree.FieldInsnNode');
var FrameNode = Java.type('org.objectweb.asm.tree.FrameNode');
var InsnList = Java.type('org.objectweb.asm.tree.InsnList');
var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');
var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');

function registerVacuumCover(method) {
    var nodes = method.instructions.toArray();
    for (var i = 0; i < nodes.length; i++) {
        if (nodes[i].getOpcode() === Opcodes.RETURN) {
            method.instructions.insertBefore(nodes[i], ASMAPI.buildMethodCall(
                'com/gtooc/common/data/GTOOCCovers', 'registerDefinitions', '()V', ASMAPI.MethodType.STATIC));
            return method;
        }
    }
    throw new Error('gtooc: cover registration anchor was not found in GTOCovers.<clinit>()V');
}

function checkVacuumCover(method) {
    var nativeCheck = new LabelNode();
    var check = new InsnList();
    check.add(new VarInsnNode(Opcodes.ALOAD, 0));
    check.add(new FieldInsnNode(Opcodes.GETFIELD, 'com/gtocore/common/recipe/condition/VacuumCondition', 'tier', 'I'));
    check.add(new VarInsnNode(Opcodes.ALOAD, 1));
    check.add(ASMAPI.buildMethodCall(
        'com/gtooc/common/cover/VacuumCover', 'satisfies',
        '(ILcom/gregtechceu/gtceu/api/recipe/handler/IRecipeHandlerHolder;)Z', ASMAPI.MethodType.STATIC));
    check.add(new JumpInsnNode(Opcodes.IFEQ, nativeCheck));
    check.add(new InsnNode(Opcodes.ICONST_1));
    check.add(new InsnNode(Opcodes.IRETURN));
    check.add(nativeCheck);
    check.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
    method.instructions.insert(check);
    method.maxStack = Math.max(method.maxStack, 2);
    ASMAPI.log('INFO', 'gtooc: installed vacuum cover support');
    return method;
}

var COREMOD = {
    'register_gtooc_vacuum_cover': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.common.data.GTOCovers',
            'methodName': '<clinit>',
            'methodDesc': '()V'
        },
        'transformer': registerVacuumCover
    },
    'check_gtooc_vacuum_cover': {
        'target': {
            'type': 'METHOD',
            'class': 'com.gtocore.common.recipe.condition.VacuumCondition',
            'methodName': 'testCondition',
            'methodDesc': '(Lcom/gregtechceu/gtceu/api/recipe/handler/IRecipeHandlerHolder;'
                + 'Lcom/gregtechceu/gtceu/api/recipe/handler/RecipeHandlerUnit;'
                + 'Lcom/gregtechceu/gtceu/api/recipe/GTRecipeDefinition;)Z'
        },
        'transformer': checkVacuumCover
    }
};

function initializeCoreMod() {
    return COREMOD;
}
