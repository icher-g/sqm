# SQM Model

This document describes the core SQM AST (Abstract Syntax Tree) model: the node hierarchy and the purpose of each node type.

The entire tree is rooted at `Node`. Everything that represents a piece of a SQL statement implements or extends `Node`.

## Scope note

`sqm-control` (SQL middleware framework) does not introduce additional AST node types.
It composes parse/validate/rewrite/render/decision behavior on top of the existing SQM model described in this document.

## Representability vs dialect support

This document describes what SQM can represent in the shared model. That is broader than what every dialect currently supports.

- A node existing in `sqm-core` means SQM can represent it in the AST.
- That does not automatically mean every parser can parse it, every renderer can emit it, or every transpiler can convert it.
- Dialect support remains explicit at the parser, renderer, validation, and transpilation layers.

Use the following table as the reference point for ambiguous cases where shared-model representability and dialect support are easy to conflate. It is not a full support matrix for every node in the tree, but it should cover the shared-model areas that are most likely to be misread as universally supported.

Status terms used below:

- `Support` means SQM currently ships support for that construct in the dialect slice.
- `Not supported by the dialect` means the construct is outside the intended feature surface of that dialect in SQM terms, so the dialect layer should reject it explicitly rather than silently accept or approximate it.
- `Not implemented by SQM` means the dialect may support related syntax or semantics, but SQM does not currently ship support for that construct in that dialect slice.

| Construct                                                    | Shared model meaning                                                                 | ANSI SQM status                                                                                  | PostgreSQL SQM status                                                                            | MySQL SQM status                                                                                 | SQL Server SQM status                                                                            | Dialect capability note                                                                                           | Notes                                                                                                                                                                        |
|--------------------------------------------------------------|--------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `StatementSequence`                                          | Ordered top-level container for zero or more parsed statements                       | `Support` for batch parsing entry points; render/validate/transpile flows are planned separately | `Support` for batch parsing entry points; render/validate/transpile flows are planned separately | `Support` for batch parsing entry points; render/validate/transpile flows are planned separately | `Support` for batch parsing entry points; render/validate/transpile flows are planned separately | Empty statements are ignored by statement sequence parsing                                                        | Shared container; single-statement APIs remain statement-only                                                                                                                |
| `DistinctSpec`                                               | Select-level distinct modifier abstraction                                           | `Support` for ANSI `DISTINCT`                                                                    | `Support` for ANSI `DISTINCT` plus shipped variants such as `DISTINCT ON`                        | `Support` for ANSI `DISTINCT`                                                                    | `Support` for ANSI `DISTINCT`                                                                    | Dialects may define additional distinct variants beyond ANSI `DISTINCT`                                           | Shared abstraction; concrete supported variants remain dialect-specific                                                                                                      |
| `AnonymousParamExpr` / `NamedParamExpr` / `OrdinalParamExpr` | Placeholder expressions for parameterized SQL                                        | `Support` for anonymous and named forms in shipped ANSI behavior                                 | `Support` for ordinal parameters such as `$1` and other shared forms in shipped scope            | `Support` for anonymous and named forms in shipped scope                                         | `Support` for anonymous and named forms in shipped scope                                         | Placeholder syntax is dialect-shaped even when the semantic role is shared                                        | Shared parameter family                                                                                                                                                      |
| `ArrayExpr` / `ArraySubscriptExpr` / `ArraySliceExpr`        | Array construction and array access semantics                                        | `Not supported by the dialect`                                                                   | `Support`                                                                                        | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | Some databases may support related array features differently                                                     | Shared semantic family primarily exercised by PostgreSQL today; MySQL and SQL Server expose JSON-oriented array access instead of the current SQL-array node family          |
| `QuantifiedSource`                                           | Source role for `ANY` / `ALL` predicates                                             | Query sources only                                                                               | Query sources plus array-expression sources                                                      | Query sources only                                                                               | Query sources only                                                                               | PostgreSQL supports array-expression sources such as `ANY(path)`                                                  | Shared role interface implemented by `Query` and `Expression`; dialects opt in to non-query sources                                                                          |
| `AtTimeZoneExpr`                                             | Time-zone conversion expression                                                      | `Not supported by the dialect`                                                                   | `Support`                                                                                        | `Not supported by the dialect`                                                                   | `Support`                                                                                        | This table records SQM dialect support, not a full claim about every database product capability                  | Shared node for a dialect-gated expression family                                                                                                                            |
| `SequenceValueExpr`                                          | Reads the next or current value from a named sequence                                | `Not supported by the dialect`                                                                   | `Support` through `nextval('seq')` / `currval('seq')`                                            | `Not supported by the dialect`                                                                   | `Support` for next values through `NEXT VALUE FOR`; current values are rejected                  | Sequence syntax is dialect-shaped even when the semantic role is shared                                           | Shared expression node for sequence reads; Oracle renders `seq.NEXTVAL` / `seq.CURRVAL`, PostgreSQL renders function syntax, and SQL Server only supports next values        |
| `HierarchicalQueryClause` / `PriorExpr`                      | Hierarchical traversal semantics attached to `SelectQuery`                           | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | Oracle currently ships parser/renderer/validation support                                                         | Shared query clause plus parent-row expression node for Oracle `START WITH`, `CONNECT BY`, `NOCYCLE`, `PRIOR`, and `ORDER SIBLINGS BY`                                       |
| `PivotTable` / `UnpivotTable`                                | Relation transforms that rotate values between rows and columns                      | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support` for the shipped compatible subset                                                      | Oracle also supports the shipped subset; unsupported options such as Oracle `PIVOT XML` remain gated              | Shared relation-transform nodes with helper nodes for pivot measures, pivot values, and unpivot input branches                                                               |
| `PatternRecognitionTable` / `MatchPattern`                   | Typed row-pattern recognition relation and grammar                                   | `Not implemented by SQM`                                                                         | `Not implemented by SQM`                                                                         | `Not implemented by SQM`                                                                         | `Not implemented by SQM`                                                                         | Oracle 12.1+ support is delivered across parser, renderer, validation, codegen, transpilation, and live execution | Shared immutable model includes typed measures, definitions, subsets, output/skip options, pattern grammar, and scoped row-pattern expressions; no raw pattern SQL is stored |
| `ResultClause`                                               | DML statement emits result rows                                                      | `Support` for the shared shape only where delivered by the ANSI-based DML slice                  | `Support` through shipped `RETURNING` support                                                    | `Not supported by the dialect` for current shipped MySQL versions                                | `Support` through shipped `OUTPUT` support                                                       | The database syntax differs by dialect (`RETURNING`, `OUTPUT`, and future equivalents)                            | Shared semantics, dialect-specific syntax                                                                                                                                    |
| `RelationResultTarget`                                       | DML result rows are redirected into a relation target                                | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support` for `OUTPUT ... INTO`                                                                  | The current shipped support is SQL Server-specific                                                                | Shared sink concept, currently only shipped for SQL Server                                                                                                                   |
| `VariableResultTarget`                                       | DML result expressions are assigned into variables                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | The current shipped support is Oracle-specific                                                                    | Shared sink concept for dialects such as Oracle `RETURNING ... INTO`; Oracle support lives in the Oracle modules                                                             |
| `OutputColumnExpr`                                           | SQL Server pseudo-row source expression such as `inserted.id`                        | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support`                                                                                        | SQL Server-specific concept                                                                                       | Kept explicit so SQL Server output semantics stay distinguishable from generic result projections                                                                            |
| `OutputStarResultItem`                                       | SQL Server pseudo-row source star such as `inserted.*`                               | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support`                                                                                        | SQL Server-specific concept                                                                                       | SQL Server-specific result item semantics                                                                                                                                    |
| `TopSpec`                                                    | Select-head row limiting model                                                       | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support`                                                                                        | `TOP`-style row limiting is dialect-specific                                                                      | Shared node for `TOP`-style semantics, currently exercised by SQL Server; PostgreSQL/MySQL row limiting remains modeled through `LimitOffset`, not `TopSpec`                 |
| `MergeStatement` / `MergeClause` family                      | Shared merge/upsert-style DML statement model                                        | `Not supported by the dialect`                                                                   | `Support` for the shipped PostgreSQL `MERGE` scope                                               | `Not supported by the dialect`                                                                   | `Support` for the shipped SQL Server `MERGE` scope                                               | The database-level feature family varies significantly across products                                            | Shared statement family with strongly dialect-gated branches and options                                                                                                     |
| `Lateral`                                                    | Correlated table-reference wrapper in `FROM`                                         | `Not supported by the dialect`                                                                   | `Support`                                                                                        | `Support`                                                                                        | `Support`                                                                                        | Some products may have related capabilities under different syntax or limits                                      | Shared relation wrapper; MySQL currently ships support for lateral derived tables from 8.0.14, and SQL Server support is expressed through `CROSS APPLY` / `OUTER APPLY`     |
| `FunctionTable`                                              | Table-valued function reference in `FROM`                                            | `Not supported by the dialect`                                                                   | `Support` in shipped PostgreSQL-oriented scope                                                   | `Not supported by SQM`                                                                           | `Support`                                                                                        | Function-table support depends on both syntax and dialect-specific function inventories                           | Shared relation kind, dialect-specific inventories and syntax; MySQL's shipped `JSON_TABLE()` surface does not map to the current generic `FunctionTable` node cleanly       |
| `JsonTable`                                                  | SQL/JSON table reference that projects JSON data as relational rows                  | `Not supported by the dialect`                                                                   | `Support` for PostgreSQL 17+ compatible subset                                                   | `Support` for compatible subset                                                                  | `Not supported by the dialect`                                                                   | Oracle also supports the shipped compatible subset                                                                | Shared relation kind with typed scalar, ordinality, exists, and nested-path column definitions; JSON path text is preserved as `JsonPathSpec` without parsing path internals |
| `OnJoin` with `STRAIGHT_JOIN`                                | Join abstraction that can carry dialect-gated join kinds                             | `Support` for ANSI join kinds                                                                    | `Support` for ANSI join kinds                                                                    | `Support` including shipped `STRAIGHT_JOIN` handling                                             | `Support` for ANSI join kinds                                                                    | Not every join kind variant is valid in every dialect                                                             | Shared join node; dialect-gated join kinds must stay explicit                                                                                                                |
| `VariableTable`                                              | Relation identified by variable semantics rather than catalog-table identity         | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support` in the current shipped SQL Server `OUTPUT INTO` slice                                  | SQL Server currently provides the shipped concrete syntax via `@var`                                              | Shared semantic node; PostgreSQL and MySQL temp tables remain `Table`, and their variable features do not provide SQL Server-style relation-backed table variables           |
| `Table`                                                      | Base table reference, including temp-table names when treated as tables by a dialect | `Support`                                                                                        | `Support`                                                                                        | `Support`                                                                                        | `Support`                                                                                        | Temp tables are still modeled as named tables when the dialect treats them that way                               | Temp tables remain `Table`, not `VariableTable`                                                                                                                              |
| `TableVersionSpec`                                           | Base-table version selector such as Oracle flashback or SQL Server system-time reads | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support`                                                                                        | Oracle also supports timestamp and SCN selectors                                                                  | Stored on `Table`; cross-dialect transpilation rejects table access modifiers unless source and target dialect are the same                                                  |
| `TablePartitionSpec`                                         | Base-table partition or subpartition specification                                   | `Not supported by the dialect`                                                                   | `Not supported by the dialect`                                                                   | `Support` for partitions                                                                         | `Not supported by the dialect`                                                                   | Oracle supports partition and subpartition specifications                                                         | Stored on `Table`; MySQL subpartitions are rejected because the shipped MySQL surface only supports `PARTITION (...)`                                                        |
| `SampledTable` / `TableSampleSpec`                           | Relation wrapper for table sampling                                                  | `Not supported by the dialect`                                                                   | `Support`                                                                                        | `Not supported by the dialect`                                                                   | `Support`                                                                                        | Oracle also supports sampling through `SAMPLE` / `SAMPLE BLOCK`                                                   | Shared sample semantics with dialect-gated methods and units; renderers reject unsupported method/unit combinations                                                          |

---

## Node hierarchy

### Tree view

```text
Node
|- StatementSequence
|  `- Statement*
|- Expression
|  |- CaseExpr
|  |- CastExpr
|  |- ConcatExpr
|  |- CollateExpr
|  |- ArrayExpr
|  |- ArraySubscriptExpr
|  |- ArraySliceExpr
|  |- AtTimeZoneExpr
|  |- ColumnExpr
|  |- OutputColumnExpr
|  |- SequenceValueExpr
|  |- PriorExpr
|  |- CellRefExpr
|  |- ModelAggregateExpr
|  |- CurrentDimensionExpr
|  |- IterationNumberExpr
|  |- PreviousModelValueExpr
|  |- PresenceValueExpr
|  |- PatternColumnExpr
|  |- ClassifierExpr
|  |- MatchNumberExpr
|  |- PatternNavigationExpr
|  |- PatternEvaluationExpr
|  |- FunctionExpr
|  |  `- FunctionExpr.Arg
|  |     |- FunctionExpr.Arg.Column
|  |     |- FunctionExpr.Arg.Literal
|  |     |- FunctionExpr.Arg.Function
|  |     `- FunctionExpr.Arg.Star
|  |- ParamExpr
|  |  |- AnonymousParamExpr
|  |  |- NamedParamExpr
|  |  `- OrdinalParamExpr
|  |- BinaryOperatorExpr
|  |- UnaryOperatorExpr
|  |- ArithmeticExpr
|  |  |- BinaryArithmeticExpr
|  |  |  |- AdditiveArithmeticExpr
|  |  |  |  |- AddArithmeticExpr
|  |  |  |  `- SubArithmeticExpr
|  |  |  |- MultiplicativeArithmeticExpr
|  |  |  |  |- DivArithmeticExpr
|  |  |  |  |- ModArithmeticExpr
|  |  |  |  `- MulArithmeticExpr
|  |  |- NegativeArithmeticExpr
|  |  `- PowerArithmeticExpr
|  |- LiteralExpr
|  |  |- DateLiteralExpr
|  |  |- TimeLiteralExpr
|  |  |- TimestampLiteralExpr
|  |  |- IntervalLiteralExpr
|  |  |- BitStringLiteralExpr
|  |  |- HexStringLiteralExpr
|  |  |- EscapeStringLiteralExpr
|  |  `- DollarStringLiteralExpr
|  |- Predicate
|  |  |- IsAnyPredicate
|  |  |- CellPresentPredicate
|  |  |- AnyAllPredicate
|  |  |- BetweenPredicate
|  |  |- ComparisonPredicate
|  |  |- ExistsPredicate
|  |  |- InPredicate
|  |  |- IsNullPredicate
|  |  |- IsDistinctFromPredicate
|  |  |- LikePredicate
|  |  |- RegexPredicate
|  |  |- NotPredicate
|  |  |- CompositePredicate
|  |  |  |- AndPredicate
|  |  |  `- OrPredicate
|  |  `- UnaryPredicate
|  `- ValueSet
|     |- QueryExpr
|     `- RowValues
|        |- RowExpr
|        `- RowListExpr
|- TypeName
|- DistinctSpec
|- SelectItem
|  |- ExprSelectItem
|  |- StarSelectItem
|  `- QualifiedStarSelectItem
|- ResultClause
|- ResultTarget
|  |- RelationResultTarget
|  `- VariableResultTarget
|- ResultItem
|  |- ExprResultItem
|  |- StarResultItem
|  |- QualifiedStarResultItem
|  `- OutputStarResultItem
|- Hint
|  |- StatementHint
|  `- TableHint
|- HintArg
|  |- IdentifierHintArg
|  |- QualifiedNameHintArg
|  |- ExpressionHintArg
|  `- GroupedHintArg
|- Statement
|  |- Query
|  |  |- CompositeQuery
|  |  |- SelectQuery
|  |  `- WithQuery
|  |- InsertStatement
|  |- UpdateStatement
|  |- DeleteStatement
|  `- MergeStatement
|- InsertSource
|  |- Query
|  `- RowValues
|- QuantifiedSource
|  |- Query
|  `- Expression
|- CteDef
|- FromItem
|  |- Join
|  |  |- CrossJoin
|  |  |- NaturalJoin
|  |  |- OnJoin
|  |  `- UsingJoin
|  `- TableRef
|     |- AliasedTableRef
|     |  |- FunctionTable
|     |  |- QueryTable
|     |  `- ValuesTable
|     |- Lateral
|     |- PatternRecognitionTable
|     |- PivotTable
|     |- SampledTable
|     |- Table
|     |- UnpivotTable
|     `- VariableTable
|- TableVersionSpec
|- TablePartitionSpec
|- TableSampleSpec
|- Assignment
|- MergeClause
|- MergeAction
|  |- MergeUpdateAction
|  |- MergeDeleteAction
|  `- MergeInsertAction
|- GroupBy
|- GroupItem
|  |- GroupItem.SimpleGroupItem
|  |- GroupItem.GroupingSet
|  |- GroupItem.GroupingSets
|  |- GroupItem.Rollup
|  `- GroupItem.Cube
|- WindowDef
|- HierarchicalQueryClause
|- ModelClause
|- MainModel
|- ReferenceModel
|- ModelColumn
|- ModelRules
|- ModelRule
|- IterationSpec
|- CellTarget
|- CellAddress
|  |- CellSelector (Value, Condition)
|  `- CellFor (Values, Range)
|- BoundSpec
|  |- BoundSpec.UnboundedPreceding
|  |- BoundSpec.Preceding
|  |- BoundSpec.CurrentRow
|  |- BoundSpec.Following
|  `- BoundSpec.UnboundedFollowing
|- FrameSpec
|  |- FrameSpec.Single
|  `- FrameSpec.Between
|- OverSpec
|  |- OverSpec.Ref
|  `- OverSpec.Def
|- PartitionBy
|- OrderBy
|- OrderItem
|- PivotMeasure
|- PivotValue
|- PatternMeasure
|- PatternDefinition
|- PatternSubset
|- RowsPerMatch
|- AfterMatchSkip
|- MatchPattern
|  |- MatchPattern.Variable
|  |- MatchPattern.Sequence
|  |- MatchPattern.Alternation
|  |- MatchPattern.Permutation
|  |- MatchPattern.Anchor
|  |- MatchPattern.Empty
|  |- MatchPattern.Exclusion
|  `- MatchPattern.Quantified
|- WhenThen
|- TopSpec
|- LimitOffset
`- UnpivotInput
```

Optional MODEL properties use documented nullable fields and accessors rather than
`Optional` members (for example the range LIKE template, model qualifier, and
iteration termination condition). Required children remain non-null.

---

## Mermaid diagram

Mermaid does not support `.` in identifiers, so all dots are replaced with `_` in the diagram:

```mermaid
graph TD
  Node --> Expression
  Node --> StatementSequence
  StatementSequence --> Statement
  Node --> TypeName
  Node --> DistinctSpec

  Expression --> CaseExpr
  Expression --> CastExpr
  Expression --> ConcatExpr
  Expression --> CollateExpr
  Expression --> ArrayExpr
  Expression --> ArraySubscriptExpr
  Expression --> ArraySliceExpr
  Expression --> AtTimeZoneExpr
  Expression --> ColumnExpr
  Expression --> OutputColumnExpr
  Expression --> SequenceValueExpr
  Expression --> PriorExpr
  Expression --> CellRefExpr
  Expression --> ModelAggregateExpr
  Expression --> CurrentDimensionExpr
  Expression --> IterationNumberExpr
  Expression --> PreviousModelValueExpr
  Expression --> PresenceValueExpr
  Expression --> PatternColumnExpr
  Expression --> ClassifierExpr
  Expression --> MatchNumberExpr
  Expression --> PatternNavigationExpr
  Expression --> PatternEvaluationExpr
  Expression --> FunctionExpr
  Expression --> ParamExpr
  Expression --> ArithmeticExpr
  Expression --> BinaryOperatorExpr
  Expression --> UnaryOperatorExpr
  Expression --> LiteralExpr
  Expression --> Predicate
  Expression --> ValueSet

  LiteralExpr --> DateLiteralExpr
  LiteralExpr --> TimeLiteralExpr
  LiteralExpr --> TimestampLiteralExpr
  LiteralExpr --> IntervalLiteralExpr
  LiteralExpr --> BitStringLiteralExpr
  LiteralExpr --> HexStringLiteralExpr
  LiteralExpr --> EscapeStringLiteralExpr
  LiteralExpr --> DollarStringLiteralExpr

  FunctionExpr --> FunctionExpr_Arg
  FunctionExpr_Arg --> FunctionExpr_Arg_Column
  FunctionExpr_Arg --> FunctionExpr_Arg_Literal
  FunctionExpr_Arg --> FunctionExpr_Arg_Function
  FunctionExpr_Arg --> FunctionExpr_Arg_Star

  ParamExpr --> AnonymousParamExpr
  ParamExpr --> NamedParamExpr
  ParamExpr --> OrdinalParamExpr

  ArithmeticExpr --> BinaryArithmeticExpr
  ArithmeticExpr --> NegativeArithmeticExpr
  ArithmeticExpr --> PowerArithmeticExpr

  BinaryArithmeticExpr --> AdditiveArithmeticExpr
  BinaryArithmeticExpr --> MultiplicativeArithmeticExpr

  AdditiveArithmeticExpr --> AddArithmeticExpr
  AdditiveArithmeticExpr --> SubArithmeticExpr

  MultiplicativeArithmeticExpr --> DivArithmeticExpr
  MultiplicativeArithmeticExpr --> ModArithmeticExpr
  MultiplicativeArithmeticExpr --> MulArithmeticExpr

  Predicate --> AnyAllPredicate
  Predicate --> BetweenPredicate
  Predicate --> ComparisonPredicate
  Predicate --> ExistsPredicate
  Predicate --> InPredicate
  Predicate --> IsNullPredicate
  Predicate --> IsDistinctFromPredicate
  Predicate --> LikePredicate
  Predicate --> RegexPredicate
  Predicate --> NotPredicate
  Predicate --> CompositePredicate
  Predicate --> UnaryPredicate
  Predicate --> IsAnyPredicate
  Predicate --> CellPresentPredicate

  CompositePredicate --> AndPredicate
  CompositePredicate --> OrPredicate

  ValueSet --> RowExpr
  ValueSet --> QueryExpr
  ValueSet --> RowListExpr

  Node --> ModelClause
  Node --> MainModel
  Node --> ReferenceModel
  Node --> ModelColumn
  Node --> ModelRules
  Node --> ModelRule
  Node --> IterationSpec
  Node --> CellTarget
  Node --> CellAddress
  CellAddress --> CellSelector
  CellAddress --> CellFor
  CellSelector --> CellSelector_Value
  CellSelector --> CellSelector_Condition
  CellFor --> CellFor_Values
  CellFor --> CellFor_Range
  SelectQuery -. model .-> ModelClause

  Node --> SelectItem
  SelectItem --> ExprSelectItem
  SelectItem --> StarSelectItem
  SelectItem --> QualifiedStarSelectItem

  Node --> ResultClause
  Node --> ResultItem
  ResultItem --> ExprResultItem
  ResultItem --> StarResultItem
  ResultItem --> QualifiedStarResultItem
  ResultItem --> OutputStarResultItem
  Node --> Hint
  Hint --> StatementHint
  Hint --> TableHint
  Node --> HintArg
  HintArg --> IdentifierHintArg
  HintArg --> QualifiedNameHintArg
  HintArg --> ExpressionHintArg
  HintArg --> GroupedHintArg
  Node --> ResultTarget
  ResultTarget --> RelationResultTarget
  ResultTarget --> VariableResultTarget

  Node --> Statement
  Statement --> Query
  Statement --> InsertStatement
  Statement --> UpdateStatement
  Statement --> DeleteStatement
  Statement --> MergeStatement
  Node --> QuantifiedSource
  QuantifiedSource --> Query
  QuantifiedSource --> Expression
  Query --> CompositeQuery
  Query --> SelectQuery
  Query --> WithQuery

  Node --> CteDef

  Node --> FromItem
  FromItem --> Join
  FromItem --> TableRef

  Join --> CrossJoin
  Join --> NaturalJoin
  Join --> OnJoin
  Join --> UsingJoin

  TableRef --> AliasedTableRef
  TableRef --> Lateral
  TableRef --> PatternRecognitionTable
  TableRef --> PivotTable
  TableRef --> SampledTable
  TableRef --> Table
  TableRef --> UnpivotTable
  TableRef --> VariableTable

  Node --> TableVersionSpec
  Node --> TablePartitionSpec
  Node --> TableSampleSpec

  AliasedTableRef --> FunctionTable
  AliasedTableRef --> QueryTable
  AliasedTableRef --> ValuesTable

  Node --> Assignment
  Node --> MergeClause
  Node --> MergeAction
  MergeAction --> MergeUpdateAction
  MergeAction --> MergeDeleteAction
  MergeAction --> MergeInsertAction

  Node --> GroupBy
  Node --> GroupItem
  GroupItem --> GroupItem_SimpleGroupItem
  GroupItem --> GroupItem_GroupingSet
  GroupItem --> GroupItem_GroupingSets
  GroupItem --> GroupItem_Rollup
  GroupItem --> GroupItem_Cube
  Node --> WindowDef
  Node --> HierarchicalQueryClause

  Node --> BoundSpec
  BoundSpec --> BoundSpec_UnboundedPreceding
  BoundSpec --> BoundSpec_Preceding
  BoundSpec --> BoundSpec_CurrentRow
  BoundSpec --> BoundSpec_Following
  BoundSpec --> BoundSpec_UnboundedFollowing

  Node --> FrameSpec
  FrameSpec --> FrameSpec_Single
  FrameSpec --> FrameSpec_Between

  Node --> OverSpec
  OverSpec --> OverSpec_Ref
  OverSpec --> OverSpec_Def

  Node --> PartitionBy
  Node --> OrderBy
  Node --> OrderItem
  Node --> PivotMeasure
  Node --> PivotValue
  Node --> PatternMeasure
  Node --> PatternDefinition
  Node --> PatternSubset
  Node --> RowsPerMatch
  Node --> AfterMatchSkip
  Node --> MatchPattern
  MatchPattern --> MatchPattern_Variable
  MatchPattern --> MatchPattern_Sequence
  MatchPattern --> MatchPattern_Alternation
  MatchPattern --> MatchPattern_Permutation
  MatchPattern --> MatchPattern_Anchor
  MatchPattern --> MatchPattern_Empty
  MatchPattern --> MatchPattern_Exclusion
  MatchPattern --> MatchPattern_Quantified
  Node --> WhenThen
  Node --> TopSpec
  Node --> LimitOffset
  Node --> UnpivotInput
```

---

## Node descriptions

### Root

- **Node**
  The common base for all AST nodes. Enables generic traversal, transformation, and rendering across the entire model.

- **StatementSequence**
  Ordered top-level container for zero or more SQL statements. Empty statements are not represented; semicolon-only gaps are ignored by statement sequence parsing.

- **Statement**
  Base type for top-level SQL statements (`Query`, `InsertStatement`, `UpdateStatement`, `DeleteStatement`, `MergeStatement`).

- **Assignment**
  Represents a single qualified target `column = expression` item used in `UPDATE` assignments.

- **InsertSource**
  Base type for INSERT value sources (`Query` and `RowValues`).

- **QuantifiedSource**
  Base role for sources accepted by `AnyAllPredicate`; standard query sources are always representable, while dialects such as PostgreSQL may also support expression sources such as arrays.

---

### Expressions

- **Expression**
  Base type for all SQL scalar expressions, predicates, value sets, literals, parameters, and arithmetic expressions.

- **CaseExpr**
  Represents a `CASE` expression (`CASE WHEN ... THEN ... ELSE ... END`), both simple and searched variants.

- **ColumnExpr**
  Reference to a column, optionally qualified with a table or alias (`u.name`).

- **SequenceValueExpr**
  Reads a named sequence value, either next value or current value. Dialects render the shared semantic node through their own syntax, such as Oracle `seq.NEXTVAL`, PostgreSQL `nextval('seq')`, or SQL Server `NEXT VALUE FOR seq`.

- **PriorExpr**
  Marks an expression as being evaluated against the parent row in a hierarchical query. The current shipped syntax support is Oracle `PRIOR <expr>` inside `CONNECT BY` predicates.

- **FunctionExpr**
  Call to a SQL function (built-in or user defined), including the function name and argument list.

- **FunctionExpr.Arg**
  Base type for function call arguments.
  - **FunctionExpr.Arg.Column** - column argument
  - **FunctionExpr.Arg.Literal** - literal argument
  - **FunctionExpr.Arg.Function** - nested function argument
  - **FunctionExpr.Arg.Star** - `*` argument for functions like `COUNT(*)`

---

### Parameters

- **ParamExpr**
  Base type for all parameter placeholders.
  - **AnonymousParamExpr** - `?`
  - **NamedParamExpr** - named params like `:name`
  - **OrdinalParamExpr** - `$1`, `$2`

---

### Arithmetic expressions

- **ArithmeticExpr** - base for numeric expressions
- **BinaryArithmeticExpr** - operations with LHS/RHS
  - **AdditiveArithmeticExpr**
    - `AddArithmeticExpr` (`a + b`)
    - `SubArithmeticExpr` (`a - b`)
  - **MultiplicativeArithmeticExpr**
    - `DivArithmeticExpr` (`a / b`)
    - `ModArithmeticExpr` (`a % b`)
    - `MulArithmeticExpr` (`a * b`)
- **NegativeArithmeticExpr** - `-x`
- **PowerArithmeticExpr** - `a ^ b`

- **BinaryOperatorExpr**
  Generic binary operator expression (`<left> <operator> <right>`). Useful for SQL constructs that are naturally expressed via operators and do not justify a dedicated node per operator.

- **UnaryOperatorExpr**
  Generic unary operator expression (`<operator><expr>`). Useful for unary operator syntax such as arithmetic signs.

---

### Operator / type expressions

- **TypeName**
  Models a SQL type name used in type-related constructs, such as casts.
  A type name can be represented either as a qualified identifier sequence (for example `schema.type`)
  or as a keyword-based type (for example `DOUBLE PRECISION`).
  Optional modifiers are supported (for example `numeric(10,2)`), as well as dialect extensions such as
  array dimensions (`text[][]`) and time zone clauses for temporal types.

- **CastExpr**
  Type cast expression (`CAST(<expr> AS <type>)` or dialect-specific shorthand).
  The cast target type is represented by a `TypeName`.

- **ConcatExpr**
  Dialect-neutral string concatenation expression. Rendered by dialects using
  either infix operator syntax such as `a || b` or function syntax such as
  `CONCAT(a, b)`.

- **CollateExpr**
  Collation selection expression (`<expr> COLLATE <collation>`).
  The collation name is stored as an identifier string.

- **ArrayExpr**
  Array constructor expression (`ARRAY[<elem1>, <elem2>, ...]`). Used for array expressions and dialect-specific array operators.

- **ArraySubscriptExpr**
  Array element access expression (`array[index]`). Represents subscript notation for accessing individual array elements. Supports chained subscripts for multidimensional arrays (for example `array[1][2]`).

- **ArraySliceExpr**
  Array slice expression (`array[lower:upper]`). Represents slice notation for extracting a subarray. Either bound may be omitted (for example `array[:5]` or `array[2:]`), with semantics determined by the SQL dialect.

- **AtTimeZoneExpr**
  Dialect-gated timezone conversion expression (`<timestamp_expr> AT TIME ZONE <timezone_expr>`).
  Converts a timestamp to a different time zone. The expression represents both a timestamp value
  and a timezone identifier (which can be a string literal or expression). This node is not supported
  by the ANSI SQL parser and renderer; it is available through the DSL and through dialect-specific
  parser and renderer implementations such as PostgreSQL and SQL Server.

---

### Literals

- **LiteralExpr**
  Constant literal value of any supported type.
  - **DateLiteralExpr** - `DATE '...'` literal
  - **TimeLiteralExpr** - `TIME '...'` literal, with optional time zone spec
  - **TimestampLiteralExpr** - `TIMESTAMP '...'` literal, with optional time zone spec
  - **IntervalLiteralExpr** - `INTERVAL '...'` literal with optional qualifier
  - **BitStringLiteralExpr** - `B'...'` literal
  - **HexStringLiteralExpr** - `X'...'` literal
  - **EscapeStringLiteralExpr** - PostgreSQL escape string literal (`E'...'`)
  - **DollarStringLiteralExpr** - PostgreSQL dollar-quoted literal (`$$...$$`)

---

### Predicates

- **Predicate**
  Base type for boolean expressions used in `WHERE`, `HAVING`, join conditions, and similar contexts.
  - **ComparisonPredicate** - binary comparisons such as `=`, `<>`, `<`, `<=`, `>`, `>=`
  - **BetweenPredicate** - `expr [NOT] BETWEEN <lower> AND <upper>`
  - **InPredicate** - `expr [NOT] IN (<values>)` where the value set can be a row list or a subquery
  - **IsNullPredicate** - `expr IS [NOT] NULL`
  - **IsDistinctFromPredicate** - `expr IS [NOT] DISTINCT FROM <other_expr>`
  - **LikePredicate** - pattern matching predicate, with mode-selected operator and optional `ESCAPE`
  - **RegexPredicate** - regular expression pattern matching predicate
  - **ExistsPredicate** - `EXISTS (<subquery>)`
  - **AnyAllPredicate** - quantified comparison such as `expr <op> ANY (...)` or `expr <op> ALL (...)`
  - **NotPredicate** - logical negation of another predicate
  - **CompositePredicate** - base type for boolean combinations
    - **AndPredicate** - conjunction of predicates
    - **OrPredicate** - disjunction of predicates
  - **UnaryPredicate** - single-expression predicate forms not covered by the dedicated predicate nodes

---

### Value sets

- **ValueSet**
  - **RowExpr** - `(a, b)`
  - **QueryExpr** - subquery value set
  - **RowListExpr** - `(1,2), (3,4)`

---

### DISTINCT

- **DistinctSpec**
  Select-level DISTINCT modifier applied to a `SelectQuery`. A `null` value indicates that the query has no DISTINCT modifier. ANSI DISTINCT is represented by `AnsiDistinct`. Dialects may provide additional `DistinctSpec` implementations such as dialect-specific variants of DISTINCT.

---

### Select list

- **SelectItem**
  - **ExprSelectItem** - expression with alias
  - **StarSelectItem** - `*`
  - **QualifiedStarSelectItem** - `t.*`

---

### Hints

- **Hint**
  Shared typed hint abstraction storing a normalized hint name plus ordered typed arguments.
  Concrete attachment-point subtypes keep statement-owned and table-owned hints distinct.

- **StatementHint**
  Typed hint attached to a statement such as `SELECT`, `INSERT`, `UPDATE`, `DELETE`, or `MERGE`.
  Dialects own the concrete syntax envelope, such as MySQL comment hints or future SQL Server `OPTION (...)` rendering.

- **TableHint**
  Typed hint attached to a table reference.
  Dialects own grouped or positional table-hint syntax such as SQL Server `WITH (...)` or MySQL `USE INDEX (...)`.

- **HintArg**
  Typed hint argument abstraction used to preserve structural argument meaning instead of raw hint-body text.
  Forms include identifier, qualified-name, expression, and grouped arguments.

- **GroupedHintArg**
  An ordered group of hint arguments. Groups can nest to express a PostgreSQL
  pg_hint_plan join pair such as `Leading(((a b) c))`.

---

### Statements

- **Query**
  - **CompositeQuery** - `UNION`, `INTERSECT`, `EXCEPT`
  - **SelectQuery** - main SELECT form, including optional `HierarchicalQueryClause`
  - **WithQuery** - `WITH` plus child query
- **InsertStatement**
  `INSERT [statement hints] INTO <table> [(columns...)] <source> [result clause]` where source is `VALUES (...)` or a query.
- **UpdateStatement**
  `UPDATE [/*+ ... */] <table> SET c1 = expr [, ...] [FROM ...] [WHERE ...]`, with optional typed statement hints stored structurally as `StatementHint` nodes.
- **DeleteStatement**
  `DELETE [/*+ ... */] FROM <table> [USING ...] [WHERE ...]`, with optional typed statement hints stored structurally as `StatementHint` nodes.
- **MergeStatement**
  `MERGE [statement hints] [TOP (...)] INTO <target> USING <source> ON <predicate> <clauses...> [result clause]`.
  The current shared slice models `WHEN MATCHED [AND ...] THEN UPDATE|DELETE`, `WHEN NOT MATCHED [AND ...] THEN INSERT ... VALUES (...)`, and `WHEN NOT MATCHED BY SOURCE [AND ...] THEN UPDATE|DELETE`.
  PostgreSQL additionally supports `DO NOTHING` for all three MERGE branch families.
  More specialized branches and SQL Server options remain dialect-gated follow-up work.
- **CteDef**
  CTE definition.

- **HierarchicalQueryClause**
  Shared semantic clause for hierarchical traversal attached to `SelectQuery`. It stores an optional `startWith` root predicate, a required `connectBy` parent-child predicate, a `noCycle` flag, and optional sibling ordering. Oracle currently renders this as `START WITH`, `CONNECT BY [NOCYCLE]`, and `ORDER SIBLINGS BY`; other shipped dialects reject it explicitly.

### Multidimensional MODEL calculations

`SelectQuery.model()` is an optional, nullable `ModelClause`, not a table wrapper.
The clause owns result-row selection, read-only reference models, and one writable
main model. It participates in query copying, recursive traversal, identity-preserving
transformation, and JSON serialization. Old query JSON without the field remains valid.

| Node                             | Represented MODEL fragment / role                                                                                  |
|----------------------------------|--------------------------------------------------------------------------------------------------------------------|
| `ModelClause`                    | The complete `MODEL ...` clause                                                                                    |
| `MainModel`                      | Optional `MAIN name`, declarations, options, and rules                                                             |
| `ReferenceModel`                 | `REFERENCE name ON (query)` with dimension/measure declarations                                                    |
| `ModelColumn`                    | Named input expression in `PARTITION BY`, `DIMENSION BY`, or `MEASURES`; role is determined by the containing list |
| `ModelRules`                     | Rule mode/order, optional iteration, and assignment list                                                           |
| `ModelRule`                      | Optional mode override, target, optional target order, and assigned expression                                     |
| `IterationSpec`                  | `ITERATE (10) UNTIL (...)`                                                                                         |
| `CellTarget`                     | Writable `sales['Bike', 2026]` on a rule's left side                                                               |
| `CellRefExpr`                    | Readable `sales['Bike', 2025]` or qualified `baseline.sales['Bike']`                                               |
| `ModelAggregateExpr`             | `SUM(sales)['Bike', sales_year BETWEEN 2023 AND 2025]`                                                             |
| `CurrentDimensionExpr`           | `CV()` or `CV(product)`                                                                                            |
| `IterationNumberExpr`            | `ITERATION_NUMBER`                                                                                                 |
| `PreviousModelValueExpr`         | `PREVIOUS(sales['Bike', 2025])` in an iteration condition                                                          |
| `PresenceValueExpr`              | `PRESENTV(cell, present, absent)` / `PRESENTNNV(...)`                                                              |
| `CellPresentPredicate`           | `cell IS PRESENT`                                                                                                  |
| `CellAddress`                    | Selector or target-only FOR generator                                                                              |
| `CellSelector.Value / Condition` | Positional expression (`2026`) or complete predicate (`sales_year = 2026`)                                         |
| `IsAnyPredicate`                 | Named `product IS ANY` or bare `ANY`; a MODEL wildcard, not quantified `AnyAllPredicate`                           |
| `CellFor.Values / Range`         | Existing `ValueSet` for scalar lists, tuples, or query-produced values; separate bounded stepped ranges            |

Declarations store the input expression and its resolved model name separately.
For `DIMENSION BY (product)`, both use `product`; for `sales_year AS year_key`,
the expression reads `sales_year` and the resolved name is `year_key`.
The DSL derives names for columns:

```java
var calculation = model()
    .partition("country")
    .dimension("product")
    .dimension("sales_year", "year_key")
    .measure("amount", "sales")
    .rule(cellTarget("sales", "Bike", 2026),
        cellRef("sales", "Bike", 2025).mul(lit(1.1)))
    .build();
var query = select(col("product"), col("year_key"), col("sales"))
    .from(tbl("sales_data"))
    .model(calculation)
    .build();
```

The generated DSL uses the same declaration shortcuts, including
`.dimension("product")` and `.measure("amount", "sales")`.
Rules, main models, and MODEL clauses accept `.rule(target, value)` and
`.rule(mode, target, orderBy, value)` directly; callers do not need to construct
a `ModelRule` first. A null mode inherits the rule-list default, and a null
ordering omits a per-rule evaluation order.

Cells can also be assembled one coordinate at a time without preparing lists:

```java
var target = cellTarget("sales")
    .address("Bike")
    .address(cellForValues("year_key", 2026, 2027))
    .build();
var source = cellRef("sales")
    .model("baseline")
    .selector("Bike")
    .selector(currentDimension("year_key"))
    .build();
```

The nested builders validate required coordinates at `build()` and produce
immutable snapshots. The full-state list and compact varargs helpers remain
available. `cellRefExpr(modelIdentifier, measureIdentifier)` starts the same
read builder with explicit identifiers. Strings in coordinates are literals,
not column names; use `col(...)` for a column expression.
Compact reads can be qualified without reopening a builder:
`cellRef("rate", "Bike").inModel("growth")`. The qualifier operation returns
an immutable cell and preserves the original selectors. Quoted names use
`inModel(id("Growth Model", QuoteStyle.DOUBLE_QUOTE))`.
Generated cell targets and reads use compact literal coordinates where possible,
for example `cellTarget("sales", "Bike", 2026L)` and
`cellRef("sales", "Bike", 2025L)`. SQL NULL remains `lit(null)` in generated
varargs calls so Java cannot interpret it as a null argument array.
An absent range template uses
`cellForRange("year_key", 2026L, 2028L, RangeDirection.INCREMENT, 1L)`,
and CV uses `currentDimension("year_key")` or `currentDimension()`.
`cellValue("Bike")`, `cellValue(2026)`, and `cellValue(null)` explicitly
wrap positional values (the last represents SQL NULL).

Conditions reuse existing comparison, BETWEEN, IN, NULL, and composite predicate
nodes. Their dimension operand is stored only inside the predicate. DSL inputs
such as `cellTarget("sales", "Bike", col("sales_year").between(2023, 2026))`
are wrapped as `CellSelector.Condition`, not positional values.

`IsAnyPredicate.dimension()` holds an optional expression: an explicit dimension
for `product IS ANY`, or empty for bare `ANY`, which relies on selector position.
Both forms use `CellSelector.Condition`; no separate wildcard-selector node is
needed. `AnyAllPredicate` instead compares a value against a quantified source.
Predicate reuse does not remove MODEL's contextual validation requirements.

Options are typed enums: `ReturnRows`, `NavigationMode`, `UniquenessMode`,
`RuleMode`, `RuleOrder`, `PresenceMode`, and `RangeDirection`.
Builders are nested in their owning interfaces. Lists, including FOR tuple rows,
are defensively copied. Required non-empty shapes and numeric literal bounds are
checked during construction; contextual name/type and Oracle legality checks are
reserved for validation.

Support boundary for #505–#506: Oracle parses and renders main/reference models,
effective options, positional and symbolic addressing, target-only FOR generators,
aggregate cells, ordered and iterative rules, and the dedicated MODEL functions
and predicates. MODEL is placed after HAVING and before final ordering. ANSI,
PostgreSQL, MySQL, and SQL Server reject the clause explicitly. Every MODEL node
has a dedicated ANSI rejecting pair and an Oracle syntax implementation.
Oracle value-limit, generator-cardinality/template, and explicit query-width checks
produce structured validation problems rather than parser/renderer exceptions.
Contextual validation (#507) separates input declarations, main rules, reference
queries, and the closed output namespace; preserves quote-aware names and known
types; and checks Oracle expression/query restrictions. MODEL-only expressions
cannot leak into nested ordinary query scopes. Oracle-to-Oracle transpilation is
exact; unsupported targets fail before rewrites and report the clause path and
source/target dialects. Java DSL generation and the Maven plugin reconstruct all
MODEL node families. Identifier normalization and column qualification preserve
MODEL namespaces. The MODEL factory in `OracleDslExecutionIT` (#508) covers
options, cell addressing/generation, rule modes/order, iteration, presence,
references, and existing DML query sources using complete deterministic row
assertions. See the [live execution matrix](../testing/ORACLE_MODEL_LIVE_EXECUTION.md)
for the focused Maven selector and delivery status.
See the [detailed design](../epics/ORACLE_MODEL_CLAUSE_DESIGN.md).
Each node's Javadoc includes SQL context and identifies the exact represented fragment.

### MERGE

- **MergeClause**
  One `WHEN ... THEN ...` branch inside a `MERGE` statement, pairing a match category with an optional clause predicate and a concrete action.
- **MergeAction**
  Base type for actions executed by a `MERGE` clause.
  - **MergeUpdateAction** - `WHEN MATCHED THEN UPDATE SET ...`
  - **MergeDeleteAction** - `WHEN MATCHED THEN DELETE`
  - **MergeDoNothingAction** - `WHEN ... THEN DO NOTHING`
  - **MergeInsertAction** - `WHEN NOT MATCHED THEN INSERT ... VALUES (...)`

---

### FROM

- **FromItem**
  - **Join**
    - **CrossJoin**
    - **NaturalJoin**
    - **OnJoin** (`INNER`, `LEFT`, `RIGHT`, `FULL`, and dialect-gated `STRAIGHT_JOIN`)
    - **UsingJoin**
  - **TableRef**
    - **AliasedTableRef** - base interface for table references that support both aliases and column aliases (derived column lists)
      - **FunctionTable** - table-valued function call used in FROM clause (for example `UNNEST(array)`, `generate_series(1,10)`)
      - **QueryTable** - derived table or subquery with optional alias and column aliases
      - **ValuesTable** - inline `VALUES` construct with optional alias
    - **VariableTable** - variable-backed table reference such as SQL Server `@audit`, currently used for `OUTPUT INTO`
    - **PatternRecognitionTable** - relation transform that recognizes typed row patterns over an ordered source
    - **PivotTable** - relation transform that rotates row values into output columns
    - **UnpivotTable** - relation transform that rotates input columns into output rows
    - **SampledTable** - wrapper that applies a `TableSampleSpec` to another table reference
    - **Lateral** - wrapper for `LATERAL`, enabling correlated references to precede FROM items
    - **Table** - base table reference (`schema.table`)

### Support notes for relation nodes

- **Table**
  Shared base-table reference. This also remains the right shared shape for dialect features such as temporary tables when they are still treated as named table objects. A base table may carry optional `TableVersionSpec` and `TablePartitionSpec` modifiers for dialects that support table versioning or direct partition access.

- **TableVersionSpec**
  Shared table-version selector for Oracle flashback reads (`AS OF TIMESTAMP`, `AS OF SCN`) and SQL Server temporal table reads (`FOR SYSTEM_TIME ...`). Dialects that do not support table version access reject it explicitly.

- **TablePartitionSpec**
  Shared selector for direct partition access such as Oracle `PARTITION (...)`, Oracle `SUBPARTITION (...)`, and MySQL `PARTITION (...)`.

- **SampledTable**
  Shared relation wrapper that stores a source `TableRef`, a `TableSampleSpec`, and an optional alias. Oracle renders it as `SAMPLE`, while PostgreSQL and SQL Server render supported `TABLESAMPLE` forms.

- **TableSampleSpec**
  Shared table sampling parameters: method, amount, unit, and optional repeatable seed. Dialect renderers and validators enforce which methods and units are valid for each SQL dialect.

- **VariableTable**
  Shared semantic node for relation-like targets identified by variable semantics rather than catalog-table identity.
  Current shipped support is SQL Server table-variable syntax such as `@audit`.
  ANSI explicitly rejects this node, and other dialects do not currently ship parser or renderer support for it.

- **PatternRecognitionTable**
  Shared relation transform for SQL row-pattern recognition. It stores a source relation, optional partitioning and ordering, named measures, output-cardinality and after-match behavior, a typed `MatchPattern`, subsets, definitions, and an optional result alias. The shared model is implemented independently of dialect syntax. Oracle 12.1+ parsing, rendering, validation, DSL code generation, exact Oracle-to-Oracle transpilation, and deterministic live-engine coverage are implemented; non-Oracle targets receive an explicit path-aware unsupported diagnostic.

- **MatchPattern**
  Sealed typed grammar family for primary variables, sequences, alternations, permutations, anchors, empty patterns, exclusions, and greedy or reluctant quantifiers. Parentheses used only for precedence are not persisted, and no variant stores raw SQL.

- **PatternMeasure**
  A measure expression with a required to be output alias. It is a dedicated clause item rather than a `SelectItem`, because stars and optional aliases are not valid measures.

- **PatternDefinition**
  Associates a primary pattern variable with the predicate that classifies its rows.

- **PatternSubset**
  Names a non-empty union of primary pattern variables.

- **RowsPerMatch** / **AfterMatchSkip**
  Structured semantic options for output cardinality, empty/unmatched-row handling, and the row at which matching resumes.

- **PatternColumnExpr** / **ClassifierExpr** / **MatchNumberExpr** / **PatternNavigationExpr** / **PatternEvaluationExpr**
  Expressions whose variable scope or evaluation semantics are specific to row-pattern recognition. Ordinary aggregate functions remain `FunctionExpr`; navigation and running/final evaluation remain explicit wrappers.

- **PivotTable**
  Shared relation transform for `PIVOT`-style row-to-column rotation. It stores the source relation, aggregate `PivotMeasure` list, the pivot-for expression, explicit `PivotValue` list, and an optional relation alias. Oracle and SQL Server ship parser, renderer, validation, JSON, and codegen support for the baseline explicit-value subset; ANSI, PostgreSQL, and MySQL reject it natively. Simple top-level pivot queries can be approximately transpiled to conditional aggregation when approximate rewrites are enabled.

- **PivotMeasure**
  Aggregate function produced by a pivot transform, with an optional output alias.

- **PivotValue**
  Explicit pivot value listed in the pivot `IN` list, with an optional output alias.

- **UnpivotTable**
  Shared relation transform for `UNPIVOT`-style column-to-row rotation. It stores the source relation, output value column or columns, output name column, `UnpivotInput` branches, null-row treatment, and an optional relation alias. Oracle and SQL Server ship parser, renderer, validation, JSON, and codegen support for the baseline subset; ANSI, PostgreSQL, and MySQL reject it natively. Simple top-level unpivot queries can be approximately transpiled to `UNION ALL` when approximate rewrites are enabled.

- **UnpivotInput**
  One input branch of an unpivot transform, pairing source column or columns with the label emitted into the unpivot name column.

---

### Grouping

- **GroupBy** - `GROUP BY` clause
- **GroupItem** - single grouping element
  - **GroupItem.SimpleGroupItem** - expression or ordinal group item
  - **GroupItem.GroupingSet** - parenthesized grouping set such as `(a, b)` or `()`
  - **GroupItem.GroupingSets** - `GROUPING SETS (...)`
  - **GroupItem.Rollup** - `ROLLUP (...)`
  - **GroupItem.Cube** - `CUBE (...)`

---

### Windowing

- **WindowDef** - window definition
- **BoundSpec** - frame bounds
- **FrameSpec** - `ROWS` or `RANGE` frame
- **OverSpec** - `OVER (...)` clause
- **PartitionBy** - `PARTITION BY` clause

---

### Ordering

- **OrderBy** - `ORDER BY`
- **OrderItem** - one ordering element

---

### Case branches

- **WhenThen** - one `WHEN ... THEN ...` clause

---

### Pagination

- **TopSpec** - select-head row limiting model for constructs such as SQL Server `TOP (...)`, including optional `PERCENT` and `WITH TIES`
- **LimitOffset** - `LIMIT` and `OFFSET` model

---

### DML result clauses

- **ResultClause** - shared DML result clause used by SQL Server `OUTPUT`, PostgreSQL/MySQL `RETURNING`, and Oracle `RETURNING ... INTO`
- **ResultItem** - base type for one projected expression or star item inside a DML result clause
- **ExprResultItem** - expression result item with an optional alias
- **StarResultItem** - unqualified `*` result item
- **QualifiedStarResultItem** - generic qualified star result item such as `t.*`
- **ResultTarget** - optional target sink for produced DML values
- **RelationResultTarget** - optional SQL Server `OUTPUT ... INTO ...` target relation and target column list, including base tables and SQL Server table variables
- **VariableResultTarget** - Oracle-style variable sink for `RETURNING ... INTO :var` targets
- **OutputColumnExpr** - SQL Server pseudo-column reference used only inside `OUTPUT`, such as `inserted.id` or `deleted.status`
- **OutputStarResultItem** - SQL Server pseudo-row-source star used only inside `OUTPUT`, such as `inserted.*` or `deleted.*`

### Support notes for DML result nodes

- **ResultClause**
  Shared semantic node for mutation-result projections. The keyword and exact syntax are dialect-specific (`RETURNING`, `OUTPUT`, and future equivalents).

- **RelationResultTarget**
  Shared semantic node for redirecting mutation-result rows into a relation target. The current shipped dialect support is SQL Server `OUTPUT ... INTO`.

- **VariableResultTarget**
  Shared semantic node for assigning mutation-result expressions into host or procedural variables. The current shipped dialect support is Oracle `RETURNING ... INTO`.

- **OutputColumnExpr** and **OutputStarResultItem**
  SQL Server-specific result projection semantics represented explicitly in the shared AST so transforms, validation, and transpilation can distinguish them from generic mutation-result projections.
