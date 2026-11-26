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
```
