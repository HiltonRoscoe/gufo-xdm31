# gUFO XQuery and XPath Data Model 3.1

Namespace `https://hiltonroscoe.com/ns/gufo/xdm#`. Turtle prefix `xdm`.

The pinned edition is XQuery and XPath Data Model 3.1, W3C Recommendation 21 March 2017, in `references/REC-xpath-datamodel-31-20170321.html`. The clause map is `docs/clause-map.md`.

The spine imports gUFO, markup, the information-item module, and the XSD 1.1 value module. Domain classes are in `ontology/data-model.ttl`. Citation records are in `ontology/references.ttl` and are not part of the reasoned graph.

## Gate

```powershell
.\ci\gate.ps1
```

On this machine, `JAVA_HOME` must point at a JDK 25 and `./mvnw test` is the same gate. Sibling checkouts `../gufo-markup`, `../gufo-infoset`, and `../gufo-xsd11-datatypes` supply the imports. `ci/upstream.lock` pins those commits.

Definitions in the Turtle are original wording. `xdm:specQuote` is declared and unused.

## Event-B

The closure has transitions. The behavior is Camille under `eventb/`. The closure document for a term declared in `ontology/data-model.ttl` is `https://hiltonroscoe.com/ns/gufo/xdm#data-model`. It imports gUFO, markup, the information-item module, and the XSD value module.

Three developments:

- `eventb/infoset-construction/` builds a node for an information item. The phase goes from pending to constructed. The node and the item stay distinct.
- `eventb/text-discard/` drops an empty text node that has a parent when that parent is constructed. The phase goes from present to discarded. Emptiness is not the whitespace test.
- `eventb/infoset-mapping/` builds an information item for a node. The phase goes from pending to mapped. The mapping does not produce a PSVI.

Each concrete machine keeps the abstract phase and sets a flag. The gluing invariant is the phase equality. `variant` is not used.

Sentences the checker rejects stay in `eventb/behavior-coverage.ttl` and are not weakened to flags: the children sequence (`∪`), the prohibition on an unexpanded entity reference (`¬`), a maximal adjacent character run (`∀`), entirely-whitespace content (`∀`), combining adjacent text (`⌢`), a document that maps to no information item (`¬`), the information items of mapped children (`∪`), and one character information item per character (`∪`). Clause 2.7.5 has no chosen document, because both the spine and the data-model module reach the atomic-value class and neither imports the other.

Markup has no Event-B model (`424a418244af04f5bcc0f4f54560c5c493710d12`). Infoset has no Event-B model (squash `80424e018064bd94ff35aa3b9848e4ab283a1396`). xml:id value normalization and id assignment are squash `5de0c4e8d361950f66802fb2ad992ac4347e3592`. XSD datatype assessment is squash `9b4aa7c2b0bf886593092ca7633e9483ae412579`. Markup, the information-item module, and the value module are imported and are not given a second machine. xml:id processing and datatype assessment are outside this closure.

The registry imports only `https://hiltonroscoe.com/ns/gufo/eventb-coverage#`. No reasoned module imports it. The Rodin job is `eventb / rodin`. It is not a required check. Proof obligations are discharged with `autoprove --strict`. Saves are not committed.

## Layout

```
references/                         pinned recommendation
ontology/foundational.ttl           spine, no domain class
ontology/data-model.ttl             items, nodes, functions, maps, arrays, mappings
ontology/data-model-abox.ttl        examples
ontology/alignment.ttl              markup:alignsWith
ontology/references.ttl             citation records
ontology/clauses.ttl                leaf manifest
ontology/coverage.ttl               one entry per leaf
cq/foundational-cq.ttl              competency questions
eventb/behavior-coverage.ttl        Event-B sentence registry
eventb/infoset-construction/        node built from an information item
eventb/text-discard/                empty parented text node dropped
eventb/infoset-mapping/             information item built from a node
```
