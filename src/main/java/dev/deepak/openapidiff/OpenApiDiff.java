package dev.deepak.openapidiff;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Lists breaking changes between two OpenAPI 3 specs (JSON). Exit code 1 if any are found. */
public class OpenApiDiff {
    static final Set<String> METHODS = new HashSet<>(Arrays.asList("get", "put", "post", "delete", "patch", "head", "options"));

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object o) { return o instanceof Map ? (Map<String, Object>) o : new LinkedHashMap<>(); }
    @SuppressWarnings("unchecked")
    static List<Object> list(Object o) { return o instanceof List ? (List<Object>) o : new ArrayList<>(); }

    static Map<String, Map<String, Object>> params(Map<String, Object> op) {
        Map<String, Map<String, Object>> r = new LinkedHashMap<>();
        for (Object p : list(op.get("parameters"))) {
            Map<String, Object> pm = map(p);
            r.put(pm.get("in") + ":" + pm.get("name"), pm);
        }
        return r;
    }

    static String type(Map<String, Object> p) { return String.valueOf(map(p.get("schema")).get("type")); }

    public static List<String> diff(Map<String, Object> oldSpec, Map<String, Object> newSpec) {
        List<String> out = new ArrayList<>();
        Map<String, Object> op = map(oldSpec.get("paths")), np = map(newSpec.get("paths"));
        for (String path : op.keySet()) {
            if (!np.containsKey(path)) { out.add("Path removed: " + path); continue; }
            Map<String, Object> oldItem = map(op.get(path)), newItem = map(np.get(path));
            for (String m : oldItem.keySet()) {
                if (!METHODS.contains(m)) continue;
                String id = m.toUpperCase() + " " + path;
                if (!newItem.containsKey(m)) { out.add("Operation removed: " + id); continue; }
                Map<String, Object> oo = map(oldItem.get(m)), no = map(newItem.get(m));
                Map<String, Map<String, Object>> opar = params(oo), npar = params(no);
                for (String k : opar.keySet()) {
                    if (!npar.containsKey(k)) out.add("Parameter removed: " + k + " in " + id);
                    else if (!type(opar.get(k)).equals(type(npar.get(k))))
                        out.add("Parameter type changed: " + k + " in " + id + " (" + type(opar.get(k)) + " -> " + type(npar.get(k)) + ")");
                }
                for (String k : npar.keySet()) {
                    if (!opar.containsKey(k) && Boolean.TRUE.equals(npar.get(k).get("required")))
                        out.add("New required parameter: " + k + " in " + id);
                }
                for (String code : map(oo.get("responses")).keySet())
                    if (!map(no.get("responses")).containsKey(code)) out.add("Response removed: " + code + " in " + id);
                if (oo.containsKey("requestBody") == false && no.containsKey("requestBody")
                        && Boolean.TRUE.equals(map(no.get("requestBody")).get("required")))
                    out.add("New required request body in " + id);
            }
        }
        return out;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) { System.err.println("Usage: OpenApiDiff <old.json> <new.json>"); System.exit(2); }
        List<String> changes = diff(map(MiniJson.parse(new String(Files.readAllBytes(Paths.get(args[0]))))),
                map(MiniJson.parse(new String(Files.readAllBytes(Paths.get(args[1]))))));
        if (changes.isEmpty()) System.out.println("No breaking changes found.");
        else { System.out.println(changes.size() + " breaking change(s):"); changes.forEach(c -> System.out.println("  - " + c)); }
        System.exit(changes.isEmpty() ? 0 : 1);
    }
}
