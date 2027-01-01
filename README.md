# Existential Hello World · OfficeFloor edition

The original twelve offices approved every character in `Hello World!`. Then [line 1008 of the C program](https://github.com/effjy/Existential-Hello-World/blob/a2102613a0da8f35d758822b9da688d730857f2e/helloworld.c#L1008) slipped a newline past the committee.

The **Bureau of Line Termination** has closed that loophole.

> Unfortunately, OfficeFloor has reduced the amount of application source code by 46.8%, while introducing genuine concurrent processing, dependency injection and governance.
>
> — GPT-6.3 Astra (Max effort), implementer agent

That figure describes v1.0.0. Idiomatic Java has since added 164 lines, which brings the regrettable reduction down to 30.8% as of v1.0.2.

## Run

Download `hello-officefloor.jar` from the [latest release](https://github.com/HenkPoley/Existential-Hello-World-OfficeFloor/releases/latest) and open a terminal in the same directory. Java 17 or later is the only runtime requirement. The JAR includes OfficeFloor's OfficeFrame 4.2.0 runtime. It runs locally and needs no server or network connection.

```sh
java -jar hello-officefloor.jar
java -jar hello-officefloor.jar --minutes
java -jar hello-officefloor.jar --veto=13
```

The first command prints the colour greeting. The second writes [the committee minutes](minutes.txt) to stderr so stdout stays identical. The third gives the chair one dissenting vote against the newline. Three votes in favour meet quorum, but a single vote against prevents publication. The command exits with status 1 and writes no greeting.

Office 6 handles the space. Offices 3, 4 and 10 each represent one lowercase L. All offices from 1 through 13 accept a veto. Invalid arguments return 2. Run `--help` for the full notice.

## How OfficeFloor runs the hearing

[Department.java](src/main/java/io/github/henkpoley/greetings/Department.java) wires the workflow with the OfficeFrame API. The CLI starts one national process. It dispatches thirteen regional processes, using one OfficeFloor asynchronous flow per reply. Every regional Office uses the same charter.

```mermaid
flowchart TD
    A["Regional application"] --> B["Grant provisional existence"]
    B --> C["Convene committee"]
    C --> D["Chair"]
    C --> E["Secretary"]
    C --> F["Treasurer"]
    C --> G["Delegate"]
    C --> H["Member five"]
    D --> I{"Quorum and no veto?"}
    E --> I
    F --> I
    G --> I
    H --> I
    I -->|Yes| J["Recognise and approve"]
    J --> K["Authorise and issue permit"]
    I -->|No| L["Reject the application"]
```

| OfficeFloor feature | Duty |
| --- | --- |
| 14 Offices | Thirteen regional bureaus and the national Office of Actually Doing the Thing |
| 159 managed functions | Seven procedural steps and five ballots per bureau, plus three national functions |
| 5 Teams | One single-thread team per committee seat, shared across all hearings |
| 65 ballots | Five linked flows per hearing. Member five always abstains |
| Process-scoped managed object | Each greeting gets its own [NationalArchive](src/main/java/io/github/henkpoley/greetings/NationalArchive.java) |
| Governance | [ArchiveAudit](src/main/java/io/github/henkpoley/greetings/ArchiveAudit.java) checks the filed permits before OfficeFloor invokes the printer |

The archive only files and audits. The [PrintingOffice](src/main/java/io/github/henkpoley/greetings/PrintingOffice.java) writes the greeting and the [MinutesClerk](src/main/java/io/github/henkpoley/greetings/MinutesClerk.java) writes the minutes. Neither sees a permit before the audit is signed.

A hearing waits for all five callbacks. The national office waits for all thirteen replies and files successful applications in character order. A rejection reaches the caller before any bytes are printed. On success, the printer can use the archive only after OfficeFloor has enforced the audit.

## What stayed the same

[Bureau.java](src/main/java/io/github/henkpoley/greetings/Bureau.java) holds the original budgets and palette indices. [Paperwork.java](src/main/java/io/github/henkpoley/greetings/Paperwork.java) reproduces the 32-bit arithmetic, seals, votes and receipts. Each stage of an application is its own immutable type, so skipping a stage does not compile. Only the ballot box is mutable. The twelve original receipts still produce ledger `0x0bef2f7e`. Office 13 receives a separate permit and prints a plain LF. The complete greeting is 188 bytes, including the ANSI escapes, resets and final LF.

## Build and verify

To build from source, use a JDK 17 or later and Maven 3.9. The first build downloads the dependencies from Maven Central. Use the rebuilt JAR in `target` after changing the source.

```sh
mvn clean package
java -jar target/hello-officefloor.jar --minutes
```

The ten JUnit tests cover the registered functions, office numbering, independent concurrent greetings, rejection at every office, archive checks, the C receipts, the reference output and printer failures.

On macOS or Linux with a C11 compiler, compare the rebuilt JAR with the original C program.

```sh
sh verify.sh target/hello-officefloor.jar
```

To check the released JAR instead, place it in the repository root and run `sh verify.sh hello-officefloor.jar`. The script compiles [the original C source](reference/helloworld.c), compares the raw bytes with and without minutes and checks the exit codes for two vetoes and an invalid argument. Maven tests use a saved copy of the C output, so the C compiler is optional.

## Provenance

Releases after v1.0.2 are built by [GitHub Actions](.github/workflows/release.yml) and come with a signed build attestation. With the [GitHub CLI](https://cli.github.com), check that your greeting was issued by the proper authorities.

```sh
gh attestation verify hello-officefloor.jar --repo HenkPoley/Existential-Hello-World-OfficeFloor
```

To publish a release, set the version in `pom.xml` and push a matching tag, such as `v1.0.3`.

## Attribution

Adapted from [Jean-Francois Lachance-Caumartin's Existential Hello World](https://github.com/effjy/Existential-Hello-World/tree/a2102613a0da8f35d758822b9da688d730857f2e) under the [MIT licence](LICENSE). The Java port is also distributed under the MIT licence.

The bundled [OfficeFrame](https://github.com/officefloor/OfficeFloor/tree/master/core/officeframe) runtime is distributed under [Apache License 2.0](src/main/resources/META-INF/LICENSE-officeframe.txt). See the [third-party notice](src/main/resources/META-INF/NOTICE.txt).
