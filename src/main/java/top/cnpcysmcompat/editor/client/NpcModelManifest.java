package top.cnpcysmcompat.editor.client;

import com.elfmcys.yesstevemodel.o0OooO00ooo0OO000O0OoOoO;
import com.elfmcys.yesstevemodel.oO0oOOoO0ooo0O0OO0oo0oo0;
import com.elfmcys.yesstevemodel.oOooooooo00OO0OOO0oO00o0;
import top.cnpcysmcompat.editor.NpcAppearance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads YSM's already-decoded metadata for the loaded NPC model, including custom bundles. */
public record NpcModelManifest(boolean available, Map<String, String> root,
                               Map<String, Map<String, String>> groups, Map<String, ConfigGroup> buttons) {
    public static NpcModelManifest load(String model) {
        var loaded = o0OooO00ooo0OO000O0OoOoO.o0OOooo0o0OO00OoOOOo0o0O().get(model);
        if (loaded == null) return empty();
        var properties = loaded.Ooooo0oooO0oooOOOoO0000O().o0OOooo0o0OO00OoOOOo0o0O();
        Map<String, String> root = new LinkedHashMap<>(properties.OOOOo0O0oO0OOo0O0O0Oo0O0());
        Map<String, Map<String, String>> groups = new LinkedHashMap<>();
        properties.oo0OoO00oOoo000O0000o0oo().forEach((id, entries) -> groups.put(id, new LinkedHashMap<>(entries)));
        Map<String, ConfigGroup> buttons = new LinkedHashMap<>();
        for (var button : properties.Ooooo0oooO0oooOOOoO0000O().values()) {
            List<Form> forms = new ArrayList<>();
            for (var form : button.oOOOo0OOO0ooooo0O00OO0o0()) {
                double min = 0, max = 1, step = 0.01;
                Map<String, String> labels = Map.of();
                if (form instanceof oOooooooo00OO0OOO0oO00o0 range) {
                    min = range.Ooooo0oooO0oooOOOoO0000O();
                    max = range.oo0OoO00oOoo000O0000o0oo();
                    step = range.OOOOo0O0oO0OOo0O0O0Oo0O0();
                } else if (form instanceof oO0oOOoO0ooo0O0OO0oo0oo0 radio) {
                    labels = new LinkedHashMap<>(radio.OOOOo0O0oO0OOo0O0O0Oo0O0());
                }
                forms.add(new Form(form.Oo0Oo0o00O00Oo0OOoOOoooo(), form.o0OOooo0o0OO00OoOOOo0o0O(),
                        form.O00OOOooOoooOoo0o0o0oO0O(), form.oOOOo0OOO0ooooo0O00OO0o0(), min, max, step, labels));
            }
            buttons.put(button.Oo0Oo0o00O00Oo0OOoOOoooo(), new ConfigGroup(button.o0OOooo0o0OO00OoOOOo0o0O(), forms));
        }
        return new NpcModelManifest(true, root, groups, buttons);
    }

    public Map<String, Form> supportedForms() {
        Map<String, Form> forms = new LinkedHashMap<>();
        buttons.values().forEach(group -> group.forms.forEach(form -> {
            if (form.supported() && NpcAppearance.isVariableKey(form.key)) forms.put(form.key, form);
        }));
        // Preset/reset radios can declare several variables, including ones without their own row.
        buttons.values().forEach(group -> group.forms.forEach(form -> {
            if (!form.type.equals("radio")) return;
            for (String script : form.labels.values()) {
                var assignments = literalAssignments(script);
                if (assignments != null) assignments.keySet().forEach(key -> forms.putIfAbsent(key,
                        new Form("radio", "", "", key, 0, 1, 0, Map.of())));
            }
        }));
        return forms;
    }

    /** Decode numeric preset data only; never execute model scripts or expressions. */
    public static Map<String, Double> literalAssignments(String script) {
        Map<String, Double> values = new LinkedHashMap<>();
        for (String statement : script.split(";")) {
            if (statement.isBlank()) continue;
            String[] pair = statement.trim().split("=", -1);
            if (pair.length != 2 || !NpcAppearance.isVariableKey(pair[0].trim())) return null;
            double value;
            try { value = Double.parseDouble(pair[1].trim()); }
            catch (NumberFormatException error) { return null; }
            if (!Double.isFinite(value) || Math.abs(value) > 1_000_000) return null;
            values.put(pair[0].trim(), value);
        }
        return values.isEmpty() ? null : values;
    }

    private static NpcModelManifest empty() {
        return new NpcModelManifest(false, Map.of(), Map.of(), Map.of());
    }

    public record ConfigGroup(String name, List<Form> forms) {}

    public record Form(String type, String title, String description, String key,
                       double min, double max, double step, Map<String, String> labels) {
        public boolean supported() {
            if (type.equals("radio")) return labels.values().stream().anyMatch(script -> literalAssignments(script) != null);
            return NpcAppearance.isVariableKey(key) && (type.equals("checkbox")
                    || type.equals("range") && Double.isFinite(min) && Double.isFinite(max)
                    && Double.isFinite(step) && max > min && step > 0);
        }

        public double normalize(double value) {
            if (type.equals("checkbox")) return value == 0 ? 0 : 1;
            if (type.equals("range")) return Math.max(min, Math.min(max, min + Math.round((value - min) / step) * step));
            return value;
        }
    }
}
