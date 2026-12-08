var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');

// GTOCore 26.11.10 中 ExportOnlyAEStockingItemList.accepts(boolean) 的运行时符号。
var STOCKING_ITEM_LIST = 'com.gtocore.\u3164\u08fa\u08e8\u08e5';
var ACCEPTS = '\u3164\u08f5\u08f0\u08ed';

function allowNonConsumableItems(method) {
    var instructions = Array.prototype.filter.call(method.instructions.toArray(), function (node) {
        return node.getOpcode() >= 0;
    });
    if (instructions.length !== 2 || instructions[0].getOpcode() !== Opcodes.ILOAD
        || instructions[0].var !== 1 || instructions[1].getOpcode() !== Opcodes.IRETURN) {
        throw new Error('gtooc: unexpected implementation of ExportOnlyAEStockingItemList.accepts');
    }
    // 允许非消耗型物品参与输入预留。库存检查和提交阶段的扣除标记由原有逻辑处理。
    method.instructions.set(instructions[0], new InsnNode(Opcodes.ICONST_1));
    ASMAPI.log('INFO', 'gtooc: enabled non-consumable items in ME stocking input buses');
    return method;
}

function initializeCoreMod() {
    return {
        'stocking_bus_non_consumable_items': {
            'target': {
                'type': 'METHOD',
                'class': STOCKING_ITEM_LIST,
                'methodName': ACCEPTS,
                'methodDesc': '(Z)Z'
            },
            'transformer': allowNonConsumableItems
        }
    };
}
