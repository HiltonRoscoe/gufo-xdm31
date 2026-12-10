package com.hiltonroscoe.gufo.xdm31;

import com.hiltonroscoe.gufo.harness.eventb.CamilleToRodin;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Camille developments and the coverage registry.
 * Union, negation, universal quantification, and concatenation are the
 * formulas EventBText rejects. They are not rewritten as flags.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String CHILDREN = "children ≔ constructed ∪ {node}";
    private static final String MAPPED_CHILDREN = "items ≔ items ∪ {child}";
    private static final String CHARACTERS = "items ≔ items ∪ {character}";
    private static final String ADJACENT = "content ≔ left ⌢ right";
    private static final String UNEXPANDED = "¬(unexpanded(item))";
    private static final String DOCUMENT_FAILURE =
            "¬(nonSpaceText(document)∨manyElements(document))";
    private static final String CHARACTER_RUN = "∀c·c∈run⇒adjacent(c)";
    private static final String WHITESPACE = "∀ch·ch∈content⇒white(ch)";
    private static final Pattern ROW = Pattern.compile(
            "(?m)^(xdm:EventB-[A-Za-z0-9_-]+ a ebcov:EventBCoverage ;.*?)(?=^xdm:EventB-|\\z)",
            Pattern.DOTALL);

    @Test
    void developmentsMatchTheRegistry() throws Exception {
        String registry = Files.readString(ROOT.resolve("eventb/behavior-coverage.ttl"), StandardCharsets.UTF_8);
        assertTrue(registry.contains("owl:imports <" + VOCABULARY + ">"));
        assertAssignmentRejection(CHILDREN, registry);
        assertAssignmentRejection(MAPPED_CHILDREN, registry);
        assertAssignmentRejection(CHARACTERS, registry);
        assertAssignmentRejection(ADJACENT, registry);
        assertPredicateRejection(UNEXPANDED, registry);
        assertPredicateRejection(DOCUMENT_FAILURE, registry);
        assertPredicateRejection(CHARACTER_RUN, registry);
        assertPredicateRejection(WHITESPACE, registry);
        assertFalse(registry.contains("phase ≔ erred"), "a rejected guard was weakened to a phase");
        assertFalse(registry.contains("childrenBuilt"), "the rejected children sequence was weakened to a flag");
        assertFalse(registry.contains("stringBuilt"));
        assertFalse(registry.contains("mappable"));
        assertFalse(registry.contains("expandedFlag"));
        assertFalse(registry.contains("spacesCollapsed"));

        Path construction = ROOT.resolve("eventb/infoset-construction");
        Path discard = ROOT.resolve("eventb/text-discard");
        Path mapping = ROOT.resolve("eventb/infoset-mapping");
        for (Path directory : List.of(construction, discard, mapping)) {
            String text = textOf(directory);
            assertFalse(text.contains("∪"), directory.toString());
            assertFalse(text.contains("¬"), directory.toString());
            assertFalse(text.contains("∀"), directory.toString());
            assertFalse(text.contains("⌢"), directory.toString());
            assertFalse(text.contains("childrenBuilt"), directory.toString());
            assertFalse(text.contains("spacesCollapsed"), directory.toString());
        }

        assertEquals(
                List.of(
                        "phase=pending",
                        "item∈InformationItem",
                        "node∈Node",
                        "processor∈Processor"),
                guards(construction.resolve("InfosetConstruction.camille")));
        assertEquals(List.of("phase ≔ constructed"), actions(construction.resolve("InfosetConstruction.camille")));
        assertEquals(
                List.of(
                        "phase=present",
                        "node∈Node",
                        "processor∈Processor",
                        "empty∈BOOL",
                        "empty=TRUE",
                        "parented∈BOOL",
                        "parented=TRUE"),
                guards(discard.resolve("TextDiscard.camille")));
        assertEquals(List.of("phase ≔ discarded"), actions(discard.resolve("TextDiscard.camille")));
        assertEquals(
                List.of(
                        "phase=pending",
                        "node∈Node",
                        "item∈InformationItem",
                        "processor∈Processor"),
                guards(mapping.resolve("InfosetMapping.camille")));
        assertEquals(List.of("phase ≔ mapped"), actions(mapping.resolve("InfosetMapping.camille")));

        Set<String> constructionRows = check(registry, construction, Set.of(
                "XdmInfosetConstruction.buc", "InfosetConstruction.bum", "InfosetConstruction_flag.bum"));
        assertTrue(constructionRows.contains("xdm:EventB-construct"));
        assertTrue(constructionRows.contains("xdm:EventB-children-sequence"));
        assertFalse(constructionRows.contains("xdm:EventB-discard"));
        assertFalse(constructionRows.contains("xdm:EventB-map"));

        Set<String> discardRows = check(registry, discard, Set.of(
                "XdmTextDiscard.buc", "TextDiscard.bum", "TextDiscard_flag.bum"));
        assertTrue(discardRows.contains("xdm:EventB-discard"));
        assertTrue(discardRows.contains("xdm:EventB-whitespace-content"));
        assertFalse(discardRows.contains("xdm:EventB-construct"));

        Set<String> mappingRows = check(registry, mapping, Set.of(
                "XdmInfosetMapping.buc", "InfosetMapping.bum", "InfosetMapping_flag.bum"));
        assertTrue(mappingRows.contains("xdm:EventB-map"));
        assertTrue(mappingRows.contains("xdm:EventB-mapping-failure"));
        assertFalse(mappingRows.contains("xdm:EventB-construct"));

        walkConstruction();
        walkDiscard();
        walkMapping();
        assertReasonedModulesOmitTheVocabulary();
    }

    private static void assertPredicateRejection(String formula, String registry) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parsePredicate(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static void assertAssignmentRejection(String formula, String registry) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parseAssignment(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static Set<String> check(String registry, Path source, Set<String> components) throws Exception {
        Path generated = Files.createTempDirectory("xdm-eventb");
        CamilleToRodin.translate(source, generated);
        return EventBText.check(generated, rowsFor(registry, components), "xdm:EventB-");
    }

    private static String rowsFor(String registry, Set<String> components) {
        Matcher rows = ROW.matcher(registry);
        StringBuilder kept = new StringBuilder();
        while (rows.find()) {
            String row = rows.group(1);
            boolean formal = row.contains("ebcov:status \"context\"")
                    || row.contains("ebcov:status \"machine\"")
                    || row.contains("ebcov:status \"refinement\"");
            if (!formal || components.stream().anyMatch(component ->
                    row.contains("ebcov:rodinComponent \"" + component + "\""))) {
                kept.append(row);
                if (!row.endsWith("\n")) {
                    kept.append('\n');
                }
            }
        }
        return kept.toString();
    }

    private static void walkConstruction() {
        State start = new State("pending", false);
        assertTrue(constructionGlue(start));
        assertTrue(constructionEnabled(start));
        State done = new State("constructed", true);
        assertEquals(new State("constructed", true), done);
        assertTrue(constructionGlue(done));
        assertFalse(constructionEnabled(done));
    }

    private static void walkDiscard() {
        State start = new State("present", false);
        assertTrue(discardGlue(start));
        assertFalse(discardEnabled(start, false, true));
        assertFalse(discardEnabled(start, true, false));
        assertTrue(discardEnabled(start, true, true));
        State done = new State("discarded", true);
        assertTrue(discardGlue(done));
        assertFalse(discardEnabled(done, true, true));
    }

    private static void walkMapping() {
        State start = new State("pending", false);
        assertTrue(mappingGlue(start));
        assertTrue(mappingEnabled(start));
        State done = new State("mapped", true);
        assertTrue(mappingGlue(done));
        assertFalse(mappingEnabled(done));
    }

    private static boolean constructionEnabled(State state) {
        return state.phase.equals("pending");
    }

    private static boolean constructionGlue(State state) {
        return state.phase.equals("constructed") == state.flag;
    }

    private static boolean discardEnabled(State state, boolean empty, boolean parented) {
        return state.phase.equals("present") && empty && parented;
    }

    private static boolean discardGlue(State state) {
        return state.phase.equals("discarded") == state.flag;
    }

    private static boolean mappingEnabled(State state) {
        return state.phase.equals("pending");
    }

    private static boolean mappingGlue(State state) {
        return state.phase.equals("mapped") == state.flag;
    }

    private static void assertReasonedModulesOmitTheVocabulary() throws Exception {
        List<Path> reasoned = new ArrayList<>();
        try (Stream<Path> ontology = Files.list(ROOT.resolve("ontology"));
                Stream<Path> questions = Files.list(ROOT.resolve("cq"))) {
            ontology.filter(path -> path.toString().endsWith(".ttl")).forEach(reasoned::add);
            questions.filter(path -> path.toString().endsWith(".ttl")).forEach(reasoned::add);
        }
        assertFalse(reasoned.isEmpty());
        for (Path file : reasoned) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file.toString());
        }
    }

    private static String textOf(Path directory) throws Exception {
        StringBuilder text = new StringBuilder();
        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".camille")).toList()) {
                text.append(Files.readString(file, StandardCharsets.UTF_8));
            }
        }
        return text.toString();
    }

    private static List<String> guards(Path camille) throws Exception {
        return formulas(camille, "@grd_");
    }

    private static List<String> actions(Path camille) throws Exception {
        return formulas(camille, "@act_");
    }

    private static List<String> formulas(Path camille, String labelPrefix) throws Exception {
        List<String> found = new ArrayList<>();
        for (String line : Files.readAllLines(camille, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            if (!trimmed.startsWith(labelPrefix)) {
                continue;
            }
            int space = trimmed.indexOf(' ');
            String formula = space < 0 ? "" : trimmed.substring(space + 1).trim();
            int comment = formula.indexOf("/*");
            if (comment >= 0) {
                formula = formula.substring(0, comment).trim();
            }
            found.add(formula);
        }
        return found;
    }

    private record State(String phase, boolean flag) {
    }
}
