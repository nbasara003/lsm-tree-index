# LSM Tree Index

An in-memory fact-table database in Java with secondary indexes built as **LSM trees** (Log-Structured Merge trees) whose levels are **B+ trees**. It supports insert, delete and select with compound `&` / `|` conditions, aggregate functions and grouping, and it can run every query either through the indexes or as a linear scan for comparison.

## How it works

- **Fact table:** each record has an `Id`, five dimension columns `D1`–`D5` and three fact columns `Fact1`–`Fact3`. Records are stored in a `HashMap` keyed by `Id`.
- **Indexes:** every dimension column has its own `LSMIndexManager`, a list of levels (`SingleLSM`). Level 0 holds up to 1,000 entries and each next level is 3× larger. When a level fills up, its entries are merged (propagated) into the next level.
- **B+ tree per level:** each LSM level stores its entries in a B+ tree with 10 keys per node. Leaf nodes are linked, so range scans are cheap.
- **Deletes as tombstones:** a delete is written as an entry with `flag = 0` and cancels the older entry during lookups and merges.
- **Two modes:** `new DBManager(true)` answers queries through the LSM indexes, and `new DBManager(false)` uses linear scans over the table.

## Query language

Each line is one instruction. A select can be followed by `+`-separated aggregates, grouping and projection.

```
ins 1001,40,50,40,60,60,1,1,1                       # Id,D1..D5,Fact1..Fact3 (an existing Id is replaced)
sel D1=20&D3=40                                     # select with AND / OR (& binds tighter than |)
sel Id=5                                            # direct lookup by Id
del D1=20&D3=40                                     # delete everything that matches
del Id=69                                           # delete by Id
sel D1=20&D3=40+min Fact1+max Fact1+avg Fact2+count # aggregates: min, max, avg, sum, count
sel D5=10|D1=30+grpD 1,0,0,0,0+count+avg Fact1+show 1,1,0,0,0,0,1,0,0
                                                    # group by D1 and show Id, D1, Fact1
```

## Project structure

```
src/
├── BplusTree/      B+ tree implementation (BPlusTree, BPlusTreeNode)
├── LSM/            LSM index: SingleLSM (one level) and LSMIndexManager (all levels)
├── databaseLogic/  DBManager (query execution), FactTable (record), Instruction (parser)
├── torka/          Tuple helper types (Torka2, Torka3)
├── PocetnoStanje.txt   initial data: 1,000 inserts
├── RazniUpiti.txt      sample queries
└── VelikoUmetanje.txt  larger dataset: 11,000 inserts
```

## Running

You need Java 21 or newer. Run from the repository root:

```bash
javac -d out $(find src -name "*.java")
java -cp out databaseLogic.DBManager
```

`DBManager.main` loads `src/PocetnoStanje.txt` and then runs the queries from `src/RazniUpiti.txt` one at a time. Press Enter to run the next query.

Code comments and output messages are in Serbian.
