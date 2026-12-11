import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.GZIPOutputStream;

public final class GenerateUltrapureWaterBlueprint {
    private static final int RADIUS = 15;
    private static final int SPAN = RADIUS * 2 + 1;
    private static final int RING_Y = 11;
    private static final int RESERVOIR_Y = 22;
    private static final int OUTLET_RADIUS = 6;
    private static final int[] CHAMBER_RADII = {
            7, 7, 6, 6, 5, 5, 4, 4, 4, 3, 3, 3, 3, 4, 4, 3, 3, 3, 2, 2, 2, 2,
            5, 6, 7, 7, 7, 7, 6, 5, 4, 2, 0
    };
    private static final Path BLUEPRINT = Path.of(
            "src/main/resources/data/gtooc/structures/ultrapure_water_generator.pattern.gz");
    private static final int[][] NEIGHBORS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private GenerateUltrapureWaterBlueprint() {}

    public static void main(String[] args) throws IOException {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: java scripts/GenerateUltrapureWaterBlueprint.java [output]");
        }
        Path output = args.length == 0 ? BLUEPRINT : Path.of(args[0]);
        char[][][] blueprint = blueprint();
        int blocks = validate(blueprint);
        Files.createDirectories(output.toAbsolutePath().getParent());
        try (var writer = new BufferedWriter(new OutputStreamWriter(
                new GZIPOutputStream(Files.newOutputStream(output)), StandardCharsets.US_ASCII))) {
            writer.write(SPAN + " " + CHAMBER_RADII.length + " " + SPAN + "\n");
            for (char[][] aisle : blueprint) {
                for (char[] row : aisle) {
                    writer.write(row);
                    writer.write('\n');
                }
            }
        }
        System.out.printf("%d x %d x %d, %d blocks -> %s%n", SPAN, CHAMBER_RADII.length, SPAN, blocks, output);
    }

    private static char[][][] blueprint() {
        char[][][] blueprint = new char[SPAN][CHAMBER_RADII.length][SPAN];
        for (char[][] aisle : blueprint) {
            for (char[] row : aisle) {
                Arrays.fill(row, ' ');
            }
        }
        addFoundation(blueprint);
        addCentralChamber(blueprint);
        addPurificationChambers(blueprint);
        addRing(blueprint);
        for (int outlet : new int[] {-OUTLET_RADIUS, OUTLET_RADIUS}) {
            addWaterfall(blueprint, outlet, 0);
            addWaterfall(blueprint, 0, outlet);
        }
        addTerminal(blueprint);
        return blueprint;
    }

    private static void addFoundation(char[][][] blueprint) {
        for (int z = -RADIUS; z <= RADIUS; z++) {
            for (int x = -RADIUS; x <= RADIUS; x++) {
                if (insideOctagon(x, z, RADIUS) && !insideOctagon(x, z, RADIUS - 3)) {
                    set(blueprint, x, 0, z, insideOctagon(x, z, RADIUS - 1) ? 'A' : 'R');
                }
                if (Math.min(Math.abs(x), Math.abs(z)) <= 1) {
                    set(blueprint, x, 0, z, x == 0 || z == 0 ? 'A' : 'R');
                }
            }
        }
    }

    private static void addCentralChamber(char[][][] blueprint) {
        // 主塔沿用 TST 的切角盘与收腰轮廓，相邻截面共用环缘以连接玻璃外壳。
        for (int y = 0; y < CHAMBER_RADII.length; y++) {
            int radius = CHAMBER_RADII[y];
            int lowerRadius = CHAMBER_RADII[Math.max(0, y - 1)];
            int upperRadius = CHAMBER_RADII[Math.min(CHAMBER_RADII.length - 1, y + 1)];
            int innerRadius = Math.min(radius, Math.min(lowerRadius, upperRadius)) - 1;
            for (int z = -radius; z <= radius; z++) {
                for (int x = -radius; x <= radius; x++) {
                    if (insideOctagon(x, z, radius)) {
                        boolean rim = !insideOctagon(x, z, innerRadius);
                        set(blueprint, x, y, z, chamberBlock(x, y, z, rim));
                    }
                }
            }
        }
    }

    private static boolean insideOctagon(int x, int z, int radius) {
        int absX = Math.abs(x);
        int absZ = Math.abs(z);
        return Math.max(absX, absZ) <= radius && absX + absZ <= radius + radius / 2;
    }

    private static char chamberBlock(int x, int y, int z, boolean rim) {
        if (y >= RESERVOIR_Y) return reservoirBlock(x, y, z, rim);
        boolean axis = x == 0 || z == 0;
        if (y <= 1) return rim ? 'R' : 'A';
        int distance = Math.abs(x) + Math.abs(z);
        if (distance == 0) return y % 3 == 0 ? 'W' : 'A';
        if (distance == 1 && y <= 4) return 'A';
        if (y == RING_Y && axis) return 'A';
        if (!rim) return '#';
        if (y == 2 || y == 7 || y == 14 || y == 19 || y == 22) return 'R';
        return axis && y % 3 == 0 ? 'A' : 'G';
    }

    private static char reservoirBlock(int x, int y, int z, boolean rim) {
        int layer = y - RESERVOIR_Y;
        if (y == CHAMBER_RADII.length - 1) return 'W';
        if (layer <= 1) return rim ? 'R' : 'A';
        if (x == 0 && z == 0) return layer % 4 == 0 ? 'W' : 'A';
        if (!rim) return '#';
        if (layer == 2) return 'A';
        if (layer == 3) {
            int absX = Math.abs(x);
            int absZ = Math.abs(z);
            if (absX == 5 && absZ == 5 || (x == 0 || z == 0) && absX + absZ == 7) return 'W';
        }
        if (layer == 6 || layer == 8 && (x == 0 || z == 0)) return 'R';
        return 'G';
    }

    private static void addPurificationChambers(char[][][] blueprint) {
        // 净化舱按级别沿外圈排列，仓体的长边与所在环边平行。
        chamber(blueprint, -5, -12,
                new String[] {".AAAAA.", "AFFAFFA", "AFFAFFA", "AFFAFFA", ".AAAAA."},
                new String[] {".AA.AA.", "AgGAGgA", "Ag#A#gA", "AgGAGgA", ".AA.AA."},
                new String[] {".AAAAA.", "AFFAFFA", "AFFAFFA", "AFFAFFA", ".AAAAA."},
                new String[] {".......", ".RR.RR.", ".FQ.QF.", ".RR.RR.", "......."});
        chamber(blueprint, -12, -5,
                new String[] {".OOOOO.", "ORRORRO", "ORRORRO", "ORRORRO", ".OOOOO."},
                new String[] {".OOOOO.", "Og...gO", "Og.H.gO", "Og...gO", ".OOOOO."},
                new String[] {".OOOOO.", "Og...gO", "Og.H.gO", "Og...gO", ".OOOOO."},
                new String[] {"..OOO..", ".Og.gO.", ".OgHgO.", ".Og.gO.", "..OOO.."},
                new String[] {"...O...", "..OgO..", "..OHO..", "..OgO..", "...O..."},
                new String[] {".......", "...O...", "..OHO..", "...O...", "......."},
                new String[] {".......", ".......", "...Q...", ".......", "......."});
        chamber(blueprint, -12, 5,
                new String[] {".LLLLL.", "LLLLLLL", "LFFFFFL", "LLLLLLL", ".LLLLL."},
                new String[] {".LLLLL.", "LgggggL", "LgFFFgL", "LgggggL", ".LLLLL."},
                new String[] {".LLLLL.", "LgggggL", "LgFFFgL", "LgggggL", ".LLLLL."},
                new String[] {".......", ".RRLRR.", "..FQF..", ".RRLRR.", "......."});
        chamber(blueprint, -5, 12,
                new String[] {".NN.NN.", "NNNSNNN", "NNNQNNN", "NNNSNNN", ".NN.NN."},
                new String[] {".NN.NN.", "NgN.NgN", "NgQQQgN", "NgN.NgN", ".NN.NN."},
                new String[] {".NN.NN.", "NgN.NgN", "NgN.NgN", "NgN.NgN", ".NN.NN."},
                new String[] {".NN.NN.", "NgN.NgN", "NgN.NgN", "NgN.NgN", ".NN.NN."},
                new String[] {".......", ".NN.NN.", "NRN.NRN", ".NN.NN.", "......."},
                new String[] {".......", ".......", ".Q...Q.", ".......", "......."});
        chamber(blueprint, 5, 12,
                new String[] {".TTTTT.", "TUSSSUT", "TUSQSUT", "TUSSSUT", ".TTTTT."},
                new String[] {"TTTTTTT", "TUGGGUT", "TU###UT", "TUGGGUT", "TTTTTTT"},
                new String[] {"TTTTTTT", "TUGGGUT", "TU#Q#UT", "TUGGGUT", "TTTTTTT"},
                new String[] {"TTTTTTT", "TUGGGUT", "TU###UT", "TUGGGUT", "TTTTTTT"},
                new String[] {".TTTTT.", ".USGSU.", ".USQSU.", ".USGSU.", ".TTTTT."},
                new String[] {".......", "..TTT..", "..TQT..", "..TTT..", "......."});
        chamber(blueprint, 12, 5,
                new String[] {".KKKKK.", "KKKKKKK", "KKKQKKK", "KKKKKKK", ".KKKKK."},
                new String[] {".K...K.", "KMeeeMK", "Ke###eK", "KMeeeMK", ".K...K."},
                new String[] {".K...K.", "KMeeeMK", "KMQeQMK", "KMeeeMK", ".K...K."},
                new String[] {".K...K.", "KMeeeMK", "Ke###eK", "KMeeeMK", ".K...K."},
                new String[] {".K...K.", ".KeeeK.", ".KeeeK.", ".KeeeK.", ".K...K."},
                new String[] {".......", "..K.K..", "..M.M..", "..K.K..", "......."});
        chamber(blueprint, 12, -5,
                new String[] {".TTTTT.", "TDDDDDT", "TDQQQDT", "TDDDDDT", ".TTTTT."},
                new String[] {"..DDD..", ".DD.DD.", ".D.Q.D.", ".DD.DD.", "..DDD.."},
                new String[] {"...D...", "..D.D..", "..DQD..", "..D.D..", "...D..."},
                new String[] {".......", "...D...", "..DQD..", "...D...", "......."},
                new String[] {"...D...", "..D.D..", "..DQD..", "..D.D..", "...D..."},
                new String[] {"..RRR..", "..DDD..", ".RDQDR.", "..DDD..", "..RRR.."},
                new String[] {".......", "...D...", "..DQD..", "...D...", "......."});
        chamber(blueprint, 5, -12,
                new String[] {".BBBBB.", "BQVQVQB", "BVQQQVB", "BQVQVQB", ".BBBBB."},
                new String[] {"..BBB..", "..VQV..", "BVQQQVB", "..VQV..", "..BBB.."},
                new String[] {"..B.B..", ".VVQVV.", ".VQQQV.", ".VVQVV.", "..B.B.."},
                new String[] {".......", "..VQV..", "..QQQ..", "..VQV..", "......."},
                new String[] {".......", "..BQB..", "..BQB..", "..BQB..", "......."},
                new String[] {".......", "...B...", "...Q...", "...B...", "......."},
                new String[] {".......", ".......", "...Q...", ".......", "......."});
    }

    private static void addRing(char[][][] blueprint) {
        for (int z = -RADIUS; z <= RADIUS; z++) {
            for (int x = -RADIUS; x <= RADIUS; x++) {
                if (insideOctagon(x, z, RADIUS) && !insideOctagon(x, z, RADIUS - 3)) {
                    if (!insideOctagon(x, z, RADIUS - 1)) {
                        set(blueprint, x, RING_Y - 1, z, 'R');
                        set(blueprint, x, RING_Y, z, 'R');
                    } else {
                        set(blueprint, x, RING_Y, z, insideOctagon(x, z, RADIUS - 2) ? 'R' : 'A');
                    }
                }
            }
        }
        for (int offset = -RADIUS; offset <= RADIUS; offset++) {
            if (Math.abs(offset) <= 3) continue;
            char conduit = Math.abs(offset) % 4 == 0 ? 'W' : 'A';
            set(blueprint, offset, RING_Y, 0, conduit);
            set(blueprint, 0, RING_Y, offset, conduit);
            char rail = Math.abs(offset) >= 13 || Math.abs(offset) % 4 == 0 ? 'R' : 'G';
            for (int side : new int[] {-1, 1}) {
                set(blueprint, offset, RING_Y, side, rail);
                set(blueprint, side, RING_Y, offset, rail);
            }
        }
        for (int x : new int[] {-10, 10}) {
            for (int z : new int[] {-10, 10}) {
                set(blueprint, x, RING_Y + 1, z, 'R');
                set(blueprint, x + Integer.signum(x), RING_Y + 1, z, 'R');
                set(blueprint, x, RING_Y + 1, z + Integer.signum(z), 'R');
                set(blueprint, x, RING_Y + 2, z, 'W');
                set(blueprint, x, RING_Y + 3, z, 'G');
            }
        }
    }

    private static void addTerminal(char[][][] blueprint) {
        for (int z = -RADIUS; z <= -7; z++) {
            int halfWidth = z == -RADIUS ? 3 : z <= -11 ? 4 : 2;
            for (int x = -halfWidth; x <= halfWidth; x++) {
                set(blueprint, x, 0, z, Math.abs(x) == halfWidth ? 'R' : 'S');
            }
            if (z != -RADIUS) set(blueprint, 0, 1, z, 'Q');
        }
        set(blueprint, 0, 1, -RADIUS, 'C');
        for (int x : new int[] {-2, -1, 1, 2}) {
            set(blueprint, x, 1, -RADIUS, 'P');
        }
        for (int side : new int[] {-1, 1}) {
            set(blueprint, side * 3, 1, -RADIUS, 'R');
            set(blueprint, side * 4, 1, -14, 'P');
            set(blueprint, side * 4, 1, -13, 'P');
            for (int z = -14; z <= -8; z++) {
                set(blueprint, side * (z <= -11 ? 3 : 2), 1, z, 'S');
            }
        }
    }

    private static void addWaterfall(char[][][] blueprint, int x, int z) {
        int collector = RING_Y + 1;
        int source = RESERVOIR_Y + 1;
        // 水源与集水座四边围合，中部的空气间隙使下落水流直接可见。
        for (int y = collector; y <= source; y++) {
            set(blueprint, x, y, z, y == source ? 'w' : '~');
            char side = '#';
            if (y == collector || y == RESERVOIR_Y - 1) {
                side = 'R';
            } else if (y == collector + 1 || y >= RESERVOIR_Y) {
                side = 'G';
            }
            set(blueprint, x - 1, y, z, side);
            set(blueprint, x + 1, y, z, side);
            set(blueprint, x, y, z - 1, side);
            set(blueprint, x, y, z + 1, side);
        }
        set(blueprint, x, source + 1, z, 'W');
    }

    private static void chamber(char[][][] blueprint, int centerX, int centerZ, String[]... layers) {
        boolean alongX = Math.abs(centerX) < Math.abs(centerZ);
        for (int radial = -2; radial <= 2; radial++) {
            int width = Math.abs(radial) == 2 ? 2 : 3;
            for (int tangent = -width; tangent <= width; tangent++) {
                int x = centerX + (alongX ? tangent : radial);
                int z = centerZ + (alongX ? radial : tangent);
                set(blueprint, x, 0, z, 'R');
                set(blueprint, x, 1, z, Math.abs(tangent) == width ? 'R' : 'A');
            }
        }
        for (int y = 0; y < layers.length; y++) {
            for (int row = 0; row < layers[y].length; row++) {
                String blocks = layers[y][row];
                for (int column = 0; column < blocks.length(); column++) {
                    char block = blocks.charAt(column);
                    if (block != '.') {
                        int x = centerX + (alongX ? column - 3 : row - 2);
                        int z = centerZ + (alongX ? row - 2 : column - 3);
                        set(blueprint, x, y + 2, z, block);
                    }
                }
            }
        }
        int riserX = alongX ? centerX : RADIUS * Integer.signum(centerX);
        int riserZ = alongX ? RADIUS * Integer.signum(centerZ) : centerZ;
        for (int y = 1; y < RING_Y; y++) {
            char casing = switch (y) {
                case 1, 5, RING_Y - 1 -> 'R';
                case 6 -> 'W';
                case 9 -> 'I';
                default -> 'A';
            };
            set(blueprint, riserX, y, riserZ, casing);
        }
        int inwardX = alongX ? 0 : Integer.signum(centerX);
        int inwardZ = alongX ? Integer.signum(centerZ) : 0;
        set(blueprint, riserX - inwardX, 2, riserZ - inwardZ, 'Q');
    }

    private static void set(char[][][] blueprint, int x, int y, int z, char block) {
        blueprint[z + RADIUS][y][x + RADIUS] = block;
    }

    private static int validate(char[][][] blueprint) {
        Set<Cell> blocks = new HashSet<>();
        int controllers = 0;
        int ports = 0;
        for (int z = 0; z < SPAN; z++) {
            for (int y = 0; y < CHAMBER_RADII.length; y++) {
                for (int x = 0; x < SPAN; x++) {
                    char symbol = blueprint[z][y][x];
                    if (symbol == 'C') controllers++;
                    if (symbol == 'P') ports++;
                    if (symbol != ' ' && symbol != '#' && symbol != 'w' && symbol != '~') {
                        blocks.add(new Cell(x, y, z));
                    }
                }
            }
        }
        if (controllers != 1 || ports != 8 || blueprint[0][1][RADIUS] != 'C') {
            throw new IllegalStateException("Invalid controller or hatch layout");
        }

        Set<Cell> remaining = new HashSet<>(blocks);
        var next = new ArrayDeque<Cell>();
        var controller = new Cell(RADIUS, 1, 0);
        remaining.remove(controller);
        next.add(controller);
        while (!next.isEmpty()) {
            Cell cell = next.removeFirst();
            for (int[] offset : NEIGHBORS) {
                var neighbor = new Cell(cell.x() + offset[0], cell.y() + offset[1], cell.z() + offset[2]);
                if (remaining.remove(neighbor)) next.add(neighbor);
            }
        }
        if (!remaining.isEmpty()) {
            throw new IllegalStateException("Disconnected blueprint blocks: " + remaining.size());
        }
        return blocks.size();
    }

    private record Cell(int x, int y, int z) {}
}
