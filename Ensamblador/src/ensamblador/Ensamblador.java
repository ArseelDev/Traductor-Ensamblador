package ensamblador;

import java.io.*;
import java.util.*;

public class Ensamblador {

    void setInstruccion(String get) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    void setLinea(int line) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    Object getCodigo() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    int getLinea() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    String traducirArchivoDetallado(File archivoSeleccionado) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    static class InstruccionInfo {
        final String tipo;
        final String opcode;
        InstruccionInfo(String tipo, String opcode) {
            this.tipo = tipo;
            this.opcode = opcode;
        }
    }

    // --- Mapa de las 35 instrucciones ---
    private static final Map<String, InstruccionInfo> INSTRUCCIONES = Map.ofEntries(
        // Tipo F, D
        Map.entry("ADDWF", new InstruccionInfo("F_D", "000111")),
        Map.entry("ANDWF", new InstruccionInfo("F_D", "000101")),
        Map.entry("COMF",  new InstruccionInfo("F_D", "001001")),
        Map.entry("DECF",  new InstruccionInfo("F_D", "000011")),
        Map.entry("INCF",  new InstruccionInfo("F_D", "001010")),
        Map.entry("IORWF", new InstruccionInfo("F_D", "000100")),
        Map.entry("MOVF",  new InstruccionInfo("F_D", "001000")),
        Map.entry("RLF",   new InstruccionInfo("F_D", "001101")),
        Map.entry("RRF",   new InstruccionInfo("F_D", "001100")),
        Map.entry("SUBWF", new InstruccionInfo("F_D", "000010")),
        Map.entry("SWAPF", new InstruccionInfo("F_D", "001110")),
        Map.entry("XORWF", new InstruccionInfo("F_D", "000110")),
        Map.entry("DECFSZ",new InstruccionInfo("F_D", "001011")),
        Map.entry("INCFSZ",new InstruccionInfo("F_D", "001111")),

        // Tipo F
        Map.entry("CLRF",  new InstruccionInfo("F", "0000011")),
        Map.entry("MOVWF", new InstruccionInfo("F", "0000001")),

        // Tipo F, B
        Map.entry("BCF",   new InstruccionInfo("F_B", "0100")),
        Map.entry("BSF",   new InstruccionInfo("F_B", "0101")),
        Map.entry("BTFSC", new InstruccionInfo("F_B", "0110")),
        Map.entry("BTFSS", new InstruccionInfo("F_B", "0111")),

        // Tipo K (8 bits)
        Map.entry("ADDLW", new InstruccionInfo("K8", "111110")),
        Map.entry("ANDLW", new InstruccionInfo("K8", "111001")),
        Map.entry("IORLW", new InstruccionInfo("K8", "111000")),
        Map.entry("MOVLW", new InstruccionInfo("K8", "110000")),
        Map.entry("RETLW", new InstruccionInfo("K8", "110100")),
        Map.entry("SUBLW", new InstruccionInfo("K8", "111100")),
        Map.entry("XORLW", new InstruccionInfo("K8", "111010")),

        // Tipo K (11 bits)
        Map.entry("CALL",  new InstruccionInfo("K11", "100")),
        Map.entry("GOTO",  new InstruccionInfo("K11", "101")),

        // Sin operandos
        Map.entry("CLRW",  new InstruccionInfo("NONE", "00000100000000")),
        Map.entry("NOP",   new InstruccionInfo("NONE", "00000000000000")),
        Map.entry("RETURN",new InstruccionInfo("NONE", "00000000001000")),
        Map.entry("RETFIE",new InstruccionInfo("NONE", "00000000001001")),
        Map.entry("SLEEP", new InstruccionInfo("NONE", "00000000011011")),
        Map.entry("CLRWDT",new InstruccionInfo("NONE", "00000000010011"))
    );

    // --- Traducción por línea ---
    public static String traducir(String linea) {
        linea = linea.trim().toUpperCase();
        if (linea.isEmpty() || linea.startsWith(";")) return "";

        String[] partes = linea.split("\\s+|,");
        String mnem = partes[0];
        InstruccionInfo info = INSTRUCCIONES.get(mnem);

        if (info == null)
            return "❌ ERROR: Instrucción desconocida -> " + mnem;

        try {
            String binario = switch (info.tipo) {
                case "F_D"  -> info.opcode + partes[2] + bin(partes[1], 7, 0, 127);
                case "F"    -> info.opcode + bin(partes[1], 7, 0, 127);
                case "F_B"  -> info.opcode + bin(partes[2], 3, 0, 7) + bin(partes[1], 7, 0, 127);
                case "K8"   -> info.opcode + bin(partes[1], 8, 0, 255);
                case "K11"  -> info.opcode + bin(partes[1], 11, 0, 2047);
                case "NONE" -> info.opcode;
                default     -> throw new IllegalArgumentException("Tipo desconocido");
            };
            String hex = binToHex(binario);
            return String.format("✅ %-10s → BIN: %s  HEX: %s", mnem, binario, hex);
        } catch (IllegalArgumentException e) {
            return "❌ ERROR: " + e.getMessage();
        } catch (ArrayIndexOutOfBoundsException e) {
            return "❌ ERROR: Operandos incompletos para " + linea;
        }
    }

    private static String bin(String valor, int bits, int min, int max) {
        int v = parseValor(valor);
        if (v < min || v > max)
            throw new IllegalArgumentException("Valor fuera de rango (" + v + ")");
        return String.format("%" + bits + "s", Integer.toBinaryString(v)).replace(' ', '0');
    }

    private static int parseValor(String txt) {
        txt = txt.trim();
        if (txt.startsWith("0X")) return Integer.parseInt(txt.substring(2), 16);
        if (txt.endsWith("H"))  return Integer.parseInt(txt.substring(0, txt.length()-1), 16);
        if (txt.startsWith("B'") && txt.endsWith("'"))
            return Integer.parseInt(txt.substring(2, txt.length()-1), 2);
        if (txt.startsWith("D'") && txt.endsWith("'"))
            return Integer.parseInt(txt.substring(2, txt.length()-1));
        return Integer.decode(txt);
    }

    private static String binToHex(String bin) {
        int val = Integer.parseInt(bin, 2);
        return String.format("%04X", val);
    }

    // --- Traduce un texto completo a solo HEX (ya existente) ---
    public String traducirTexto(String codigoFuente) {
        String[] lineas = codigoFuente.split("\\r?\\n");
        List<String> hexLines = new ArrayList<>();
        List<Integer> errores = new ArrayList<>();

        for (int i = 0; i < lineas.length; i++) {
            String linea = lineas[i];
            String out = traducir(linea);
            if (out == null || out.trim().isEmpty()) continue;
            if (out.startsWith("❌")) {
                errores.add(i + 1);
            } else {
                String hex = null;
                int idx = out.indexOf("HEX:");
                if (idx != -1) {
                    hex = out.substring(idx + 4).trim();
                    int sp = hex.indexOf(' ');
                    if (sp != -1) hex = hex.substring(0, sp).trim();
                } else {
                    String[] parts = out.trim().split("\\s+");
                    hex = parts[parts.length - 1];
                }
                if (hex == null || hex.isEmpty()) {
                    errores.add(i + 1);
                } else {
                    hexLines.add(hex);
                }
            }
        }

        if (!errores.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("ERROR DE SINTAXIS EN LINEA(S): ");
            for (int i = 0; i < errores.size(); i++) {
                sb.append(errores.get(i));
                if (i < errores.size() - 1) sb.append(", ");
            }
            throw new IllegalArgumentException(sb.toString());
        }

        return String.join("\n", hexLines);
    }

    // --- Nuevo método con HEX y BIN detallado ---
    public String traducirTextoDetallado(String codigoFuente) throws IOException {
        StringBuilder salida = new StringBuilder();
        String[] lineas = codigoFuente.split("\\r?\\n");

        for (String linea : lineas) {
            linea = linea.trim();
            if (linea.isEmpty()) continue;

            String resultado = traducir(linea);
            if (resultado.startsWith("❌")) {
                salida.append(resultado).append("\n");
                continue;
            }

            int idxBin = resultado.indexOf("BIN:");
            int idxHex = resultado.indexOf("HEX:");

            String bin = idxBin != -1 ? resultado.substring(idxBin + 4, idxHex).trim() : "N/A";
            String hex = idxHex != -1 ? resultado.substring(idxHex + 4).trim() : "N/A";

            salida.append(hex).append("   ; ").append(bin).append("\n");
        }

        return salida.toString();
    }

    public String traducirArchivo(File archivo) throws IOException {
        if (archivo == null) throw new IllegalArgumentException("Archivo nulo");
        List<String> lineas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }
        }
        return traducirTexto(String.join("\n", lineas));
    }

    // --- Modo consola (opcional) ---
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Ensamblador e = new Ensamblador();

        System.out.println("=== Traductor PIC16F84A ===");
        System.out.println("Ejemplo: ADDWF 0x20,1  |  MOVLW 0x55  |  BTFSS 0x10,3  |  NOP");
        System.out.println("Escribe 'salir' para terminar.\n");

        while (true) {
            System.out.print("> ");
            String linea = sc.nextLine();
            if (linea.equalsIgnoreCase("salir")) break;
            try {
                System.out.println(e.traducirTextoDetallado(linea));
            } catch (IOException ex) {
                System.out.println("❌ Error: " + ex.getMessage());
            }
        }
    }
}
