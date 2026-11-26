# XQuery and XPath Data Model 3.1, 21 March 2017

Pinned copy: `references/REC-xpath-datamodel-31-20170321.html`. No corrigendum is in force.

Board IRI `https://hiltonroscoe.com/ns/gufo/xdm#`, prefix `xdm`. Confirmed before any class.

An item is a node, a function item, or an atomic value, and the same individual is a sequence of length one. A node is not an information item, not an XML element, and not an XPath 1.0 element node. A sequence is not a node-set. Atomic values are the datatype owner's abstract individuals. A datatype is a type. Function items, maps, and arrays are classes. Construction from an infoset is a mapping. The static context and the dynamic context are not classes here.

## Incorporated documents

“Latest version” is not an edition match. T3 does not apply: where two editions are both allowed, the recommendation does not say that one modeled edition’s axioms hold for every alternative.

| Document | Cited edition | Modeled edition | Row |
|---|---|---|---|
| XML 1.0 | XML 1.0 (Fifth Edition), 26 November 2008 | XML 1.0 (Fifth Edition), 26 November 2008 | Edition match. Not an import. A node is not an element. `markup:alignsWith` in `ontology/alignment.ttl`. |
| XML Information Set | XML Information Set (Second Edition), 4 February 2004 | XML Information Set (Second Edition), 4 February 2004 | Edition match. Import `https://hiltonroscoe.com/ns/gufo/infoset#information-items` at current main `79df01ee`. Items are not redeclared. A node is not a subclass of an item. Construction is `InfosetConstruction`. |
| Namespaces in XML 1.0 | Namespaces in XML 1.0 (Third Edition), 8 December 2009 | Namespaces in XML 1.0 (Third Edition), 8 December 2009 | Edition match for this document. Namespaces 1.1 is also normative, so T3 does not apply. Not an import. A namespace node aligns with a prefix binding. |
| Namespaces in XML 1.1 | Namespaces in XML 1.1 (Second Edition), 16 August 2006 | Namespaces in XML 1.1 (Second Edition), 16 August 2006 | Also normative. A namespace name is an IRI there and a URI in 1.0. This data model compares character strings and does not require the check. Not an import. |
| xml:id | xml:id Version 1.0, 9 September 2005 | xml:id Version 1.0, 9 September 2005 | Edition match. Not an import. The is-id accessor is a boolean. An attribute node aligns with `xmlid:XmlIdAttribute` and is not that intrinsic mode. |
| XDM 2.0 | 14 December 2010 | none | Earlier edition. Citation only. |
| XPath 3.1 | XML Path Language (XPath) 3.1, 21 March 2017 | none | T4. No ontology. The static context and the dynamic context are not classes here. |
| XPath 1.0 | XPath 1.0, 16 November 1999 | XPath 1.0, 16 November 1999 | The node-set axioms do not hold of a sequence. Not an import. Not a subclass. Alignment only. |
| Functions and Operators 3.1 | 21 March 2017 | none | Not imported. A function item is a class here. A callable body is not an axiom. |
| XSD 1.1 Part 2 | 5 April 2012 | 5 April 2012 | Import `https://hiltonroscoe.com/ns/gufo/xsddt#values` at `2d5a1163`. Atomic values and datatype classes are not redeclared. `xs:untyped` and `xs:untypedAtomic` are types added here. |
| XSD 1.0 Part 2 | 28 October 2004 | none | Earlier edition. Not imported as if it were 1.1. |
| XSD structures 1.0 and 1.1 | 28 October 2004, or 5 April 2012 | none | T2. PSVI construction is recorded. Neither structures ontology is imported. |
| Serialization 3.1 | 21 March 2017 | none | Not imported. No serialization class is declared. |
| Formal Semantics | 14 December 2010 | none | T4. Not axiomatized. |
| RFC 2119 | March 1997 | none | T4. |
| RFC 3986 | January 2005 | none | T4. Base URI and document URI are literals. No second URI class. |
| RFC 3987 | January 2005 | none | T4. A namespace name is not required to be a valid IRI. |
| Character Model | 15 February 2005 | none | T4. |
| XML Base | XML Base (Second Edition), 28 January 2009 | none | Informative. The base-uri accessor is a literal. Not an import. |

## Modules

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO, markup | Import | The spine |
| Information items | Import of the item module | The spine. Items are not redeclared |
| Atomic values and datatypes | Import of the values module | The spine. `xsddt:AtomicValue` is a subclass of `Item` |
| XML, Namespaces, xml:id, XPath 1.0 | Alignment | `ontology/alignment.ttl`. Not a subclass and not an import |
| Items, nodes, functions, maps, arrays, mappings, the two added types | Domain classes | `ontology/data-model.ttl` |
| Citation records | Not in the reasoned graph | `ontology/references.ttl` |

Every class that is not a datatype names the particular first, then the stereotype. A datatype is `gufo:Type` and is not an abstract individual. No class is a quality. No gloss is a process. The processor is a functional complex. The infoset construction is a mapping, not an event and not a relator.

The data-model module does not `owl:imports` the spine IRI. That IRI is the shared owner. The gate copies the module into the spine.

| Phase | Module | What is in this revision |
|---|---|---|
| P1 | `ontology/foundational.ttl` | Spine. No domain class. |
| P2 | `ontology/data-model.ttl` | The model. |
| P2 | `ontology/alignment.ttl` | `markup:alignsWith` for the same idea. |
| P2 | `ontology/references.ttl` | Citation records. |
| Recorded | 2.7.3, 2.7.7, 3.1, 3.3 | Edition choice, negative zero, direct construction, PSVI. |
| Not a class | static context, dynamic context | Owned by XPath 3.1. Not declared. |
| Not redeclared | `yearMonthDuration`, `dayTimeDuration` | Already in the datatype ontology. |

## Leaves

| Number | Leaf | Addressed by |
|---|---|---|
| 1 | Introduction | `XdmRecommendation`, `XdmLanguage` |
| 2.3 | Node identity | `Node` |
| 2.4 | Document order | `precedes` |
| 2.5 | Sequences and items | `Sequence`, `Item` |
| 2.6 | Namespace names | `ExpandedQName` |
| 2.7.1 | Representation of types | `ExpandedQName` |
| 2.7.2 | Predefined types added here | `untyped`, `untypedAtomic` |
| 2.7.3 | XML and XSD versions | recorded |
| 2.7.4 | Type system | `Item` |
| 2.7.5 | Atomic values | `xsddt:AtomicValue` |
| 2.7.6 | String values | `stringValue` |
| 2.7.7 | Negative zero | recorded |
| 2.8.1 | Functions | `FunctionItem` |
| 2.8.2 | Map items | `MapItem` |
| 2.8.3 | Array items | `ArrayItem` |
| 3.1 | Direct construction | recorded |
| 3.2 | Construction from an infoset | `InfosetConstruction` |
| 3.3 | Construction from a PSVI | recorded |
| 4 | Infoset mapping | `InfosetMapping` |
| 5.1–5.16 | Accessors | one property each; node-kind is `Node` |
| 6.1–6.7 | The seven node kinds | one class each |
| 7 | Conformance | `XdmProcessor` |
| A | XML Information Set conformance | `InfosetConstruction` |

Per-kind construction tables and accessor tables inside section 6 are the same properties and the same mapping. They are not a second class per column. Terminology, notation, the glossary, and the non-normative summaries are not leaves.
