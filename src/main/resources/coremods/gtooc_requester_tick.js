var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');
var Opcodes = Java.type('org.objectweb.asm.Opcodes');

// GTOCore 26.11.10 将 ME 请求器的轮询请求覆写为 100-200 tick。
// 原常量替换为配置访问器调用，由 config/gtooc-common.toml 的 requesterTickFix 控制。

function initializeCoreMod() {
    return {
        'gtooc_requester_tick_interval': {
            'target': {
                'type': 'METHOD',
                'class': 'com.gtocore.mixin.merequester.RequesterBlockEntityMixin',
                'methodName': 'getTickingRequest',
                'methodDesc': '(Lappeng/api/networking/IGridNode;)Lappeng/api/networking/ticking/TickingRequest;'
            },
            'transformer': function(method) {
                var nodes = method.instructions.toArray();
                var patched = 0;
                for (var i = 4; i < nodes.length; i++) {
                    var node = nodes[i];
                    if (node.getOpcode() !== Opcodes.INVOKESPECIAL) continue;
                    if (node.owner !== 'appeng/api/networking/ticking/TickingRequest') continue;
                    if (node.name !== '<init>' || node.desc !== '(IIZZ)V') continue;

                    // 参数顺序为 min、max、isSleeping、canBeAlerted。
                    var minNode = nodes[i - 4];
                    var maxNode = nodes[i - 3];
                    if (minNode.getOpcode() !== Opcodes.BIPUSH || minNode.operand !== 100) {
                        throw new Error('gtooc: requester tick anchor mismatch: min rate is ' +
                            minNode.getOpcode() + '/' + minNode.operand);
                    }
                    if (maxNode.getOpcode() !== Opcodes.SIPUSH || maxNode.operand !== 200) {
                        throw new Error('gtooc: requester tick anchor mismatch: max rate is ' +
                            maxNode.getOpcode() + '/' + maxNode.operand);
                    }

                    method.instructions.set(minNode, ASMAPI.buildMethodCall(
                        'com/gtooc/common/config/GTOOCCommonConfig',
                        'minTickRate',
                        '()I',
                        ASMAPI.MethodType.STATIC
                    ));
                    method.instructions.set(maxNode, ASMAPI.buildMethodCall(
                        'com/gtooc/common/config/GTOOCCommonConfig',
                        'maxTickRate',
                        '()I',
                        ASMAPI.MethodType.STATIC
                    ));
                    patched++;
                }
                if (patched !== 1) {
                    throw new Error('gtooc: expected one RequesterBlockEntityMixin TickingRequest, found ' + patched);
                }
                ASMAPI.log('INFO', 'gtooc: routed the ME requester tick interval through gtooc-common.toml');
                return method;
            }
        }
    };
}
