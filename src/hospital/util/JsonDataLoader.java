package hospital.util;

import hospital.model.Doctor;
import hospital.model.Patient;
import hospital.repository.DoctorRepository;
import hospital.repository.PatientRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JsonDataLoader {
    private static final Pattern FIELD_PATTERN = Pattern.compile(
            "\"((?:[^\"\\\\]|\\\\.)*)\"\\s*:\\s*(?:\"((?:[^\"\\\\]|\\\\.)*)\"|(-?\\d+))");

    private JsonDataLoader() {
    }

    public static Path resolveStoragePath(String fileName) {
        Path direct = Path.of("data", fileName);
        if (Files.exists(direct) || Files.isDirectory(Path.of("data"))) {
            return direct;
        }
        Path parent = Path.of("..", "data", fileName);
        if (Files.exists(parent) || Files.isDirectory(Path.of("..", "data"))) {
            return parent;
        }
        return direct;
    }

    public static void loadPatients(PatientRepository repo, Path path) throws IOException {
        String content = Files.readString(path);
        for (Map<String, Object> obj : parseObjectArray(content)) {
            repo.save(patientFromMap(obj));
        }
    }

    public static void loadDoctors(DoctorRepository repo, Path path) throws IOException {
        String content = Files.readString(path);
        for (Map<String, Object> obj : parseObjectArray(content)) {
            repo.save(doctorFromMap(obj));
        }
    }

    public static Patient patientFromMap(Map<String, Object> obj) {
        return new Patient(
                requireInt(obj, "id"),
                requireString(obj, "name"),
                requireInt(obj, "age"),
                requireString(obj, "phone"),
                requireString(obj, "ailment"),
                requireString(obj, "bloodGroup"));
    }

    public static Map<String, Object> patientToMap(Patient patient) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", patient.getId());
        map.put("name", patient.getName());
        map.put("age", patient.getAge());
        map.put("phone", patient.getPhone());
        map.put("ailment", patient.getAilment());
        map.put("bloodGroup", patient.getBloodGroup());
        return map;
    }

    public static Doctor doctorFromMap(Map<String, Object> obj) {
        return new Doctor(
                requireInt(obj, "id"),
                requireString(obj, "name"),
                requireInt(obj, "age"),
                requireString(obj, "phone"),
                requireString(obj, "specialization"),
                requireString(obj, "roomNumber"));
    }

    public static Map<String, Object> doctorToMap(Doctor doctor) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", doctor.getId());
        map.put("name", doctor.getName());
        map.put("age", doctor.getAge());
        map.put("phone", doctor.getPhone());
        map.put("specialization", doctor.getSpecialization());
        map.put("roomNumber", doctor.getRoomNumber());
        return map;
    }

    public static List<Map<String, Object>> parseObjectArray(String json) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return list;
        }
        String trimmed = json.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) {
            throw new IllegalArgumentException("JSON must be an array.");
        }
        int start = -1;
        boolean inString = false;
        boolean escaped = false;
        for (int i = 1; i < trimmed.length() - 1; i++) {
            char c = trimmed.charAt(i);
            if (escaped) {
                escaped = false;
            } else if (c == '\\' && inString) {
                escaped = true;
            } else if (c == '"') {
                inString = !inString;
            } else if (!inString && c == '{') {
                start = i;
            } else if (!inString && c == '}' && start != -1) {
                list.add(parseObject(trimmed.substring(start + 1, i)));
                start = -1;
            }
        }
        return list;
    }

    public static void writeObjectArray(Path path, List<Map<String, Object>> items) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, formatObjectArray(items));
    }

    private static Map<String, Object> parseObject(String body) {
        Map<String, Object> map = new LinkedHashMap<>();
        Matcher matcher = FIELD_PATTERN.matcher(body);
        while (matcher.find()) {
            String key = unescape(matcher.group(1));
            Object value = matcher.group(2) != null
                    ? unescape(matcher.group(2))
                    : Integer.parseInt(matcher.group(3));
            map.put(key, value);
        }
        return map;
    }

    private static String unescape(String s) {
        if (s.indexOf('\\') == -1) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    default -> sb.append(next);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String formatObjectArray(List<Map<String, Object>> items) {
        if (items.isEmpty()) {
            return "[]\n";
        }
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < items.size(); i++) {
            sb.append("  {\n");
            Map<String, Object> obj = items.get(i);
            int fieldIndex = 0;
            int fieldCount = obj.size();
            for (Map.Entry<String, Object> entry : obj.entrySet()) {
                sb.append("    \"")
                        .append(escapeString(entry.getKey()))
                        .append("\": ")
                        .append(formatValue(entry.getValue()));
                if (++fieldIndex < fieldCount) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("  }");
            if (i + 1 < items.size()) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");
        return sb.toString();
    }

    private static String formatValue(Object value) {
        if (value instanceof Number) {
            return value.toString();
        }
        return "\"" + escapeString(String.valueOf(value)) + "\"";
    }

    private static String escapeString(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    private static int requireInt(Map<String, Object> obj, String key) {
        Object value = obj.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Missing or invalid integer field: " + key);
    }

    private static String requireString(Map<String, Object> obj, String key) {
        Object value = obj.get(key);
        if (value instanceof String str) {
            return str;
        }
        throw new IllegalArgumentException("Missing or invalid string field: " + key);
    }
}
