/*
 * HELLO WORLD ENTERPRISE EDITION
 * Department of Existential Programming
 *
 * Mission statement: To communicate a modest greeting by means of an
 * entirely disproportionate amount of institutional infrastructure.
 *
 * No network. No threads. No files. No useful configuration options.
 * This is a genuine C program suffering from an imaginary bureaucracy.
 *
 * Every character must undergo identity verification, committee review,
 * a reversible mathematical transformation, interdepartmental transport,
 * colour accreditation, and final approval from the Office of Printing.
 * The space character receives the same treatment. Equality matters.
 */

#include <stdio.h>
#include <stdint.h>
#include <stddef.h>
#include <stdlib.h>

#define GREETING_CAPACITY 12u
#define MINIMUM_QUORUM 3u
#define DOCUMENT_MAGIC UINT32_C(0x48454c4f)
#define COMMITTEE_SIZE 5u
#define ANSI_ESCAPE "\033["

/* Chapter I: The constitutional framework. */
typedef enum {
    STATUS_NOT_YET_EXISTING = 0,
    STATUS_EXISTENCE_PROVISIONAL,
    STATUS_EXISTENCE_RECOGNIZED,
    STATUS_EXISTENCE_APPROVED,
    STATUS_EXISTENCE_IRREVOCABLY_PRINTABLE
} ExistentialStatus;

typedef enum {
    DEPARTMENT_OF_LETTERS = 17,
    DEPARTMENT_OF_SPACES = 23,
    DEPARTMENT_OF_PUNCTUATION = 29
} Department;

typedef struct {
    uint32_t magic;
    uint32_t serial;
    uint32_t payload;
    uint32_t seal;
    unsigned position;
    unsigned color;
    Department department;
    ExistentialStatus status;
} CharacterApplication;

typedef struct {
    unsigned in_favor;
    unsigned against;
    unsigned abstentions;
} CommitteeMinutes;

typedef struct {
    unsigned char glyph;
    unsigned color;
    unsigned position;
    uint32_t receipt;
} PrintingPermit;

typedef struct {
    PrintingPermit permits[GREETING_CAPACITY];
    unsigned count;
    uint32_t ledger;
} NationalGreetingArchive;

/* Chapter II: Mathematical operations that did not need to be here. */
static uint32_t rotate_left_one(uint32_t value)
{
    return (value << 1u) | (value >> 31u);
}

static uint32_t rotate_right_one(uint32_t value)
{
    return (value >> 1u) | (value << 31u);
}

static uint32_t bureaucratic_key(unsigned position)
{
    uint32_t value = UINT32_C(0x13579bdf);
    for (unsigned i = 0; i <= position; ++i) {
        value = rotate_left_one(value);
        value ^= UINT32_C(0x01010101);
        value += UINT32_C(0x1020304);
    }
    return value;
}

static uint32_t encode_identity(unsigned char glyph, unsigned position)
{
    uint32_t value = (uint32_t)glyph;
    value ^= bureaucratic_key(position);
    value = rotate_left_one(value);
    value += UINT32_C(0x12345678);
    return value;
}

static uint32_t decode_identity(uint32_t payload, unsigned position)
{
    payload -= UINT32_C(0x12345678);
    payload = rotate_right_one(payload);
    payload ^= bureaucratic_key(position);
    return payload;
}

static uint32_t calculate_seal(const CharacterApplication *application)
{
    uint32_t seal = DOCUMENT_MAGIC;
    seal = rotate_left_one(seal ^ application->serial);
    seal = rotate_left_one(seal ^ application->payload);
    seal = rotate_left_one(seal ^ (uint32_t)application->position);
    seal = rotate_left_one(seal ^ (uint32_t)application->color);
    seal = rotate_left_one(seal ^ (uint32_t)application->department);
    return seal;
}

static int document_is_real(const CharacterApplication *application)
{
    return application->magic == DOCUMENT_MAGIC &&
           application->position < GREETING_CAPACITY &&
           application->color <= 255u &&
           application->seal == calculate_seal(application);
}

/* Chapter III: An error department which hopes to remain unemployed. */
static void administrative_catastrophe(const char *reason)
{
    fprintf(stderr, "Greeting application denied: %s\n", reason);
    exit(EXIT_FAILURE);
}

static void demand(int condition, const char *reason)
{
    if (!condition) {
        administrative_catastrophe(reason);
    }
}

/* Chapter IV: Meetings. Far too many meetings. */
static CommitteeMinutes convene_committee(const CharacterApplication *application)
{
    CommitteeMinutes minutes = {0u, 0u, 0u};
    for (unsigned member = 0; member < COMMITTEE_SIZE; ++member) {
        if (!document_is_real(application)) {
            ++minutes.against;
        } else if (member == 4u) {
            /* The fifth member is still looking for the agenda. */
            ++minutes.abstentions;
        } else {
            ++minutes.in_favor;
        }
    }
    return minutes;
}

static void grant_provisional_existence(CharacterApplication *application)
{
    demand(application->status == STATUS_NOT_YET_EXISTING,
           "Applicant already exists; please submit a duplicate form.");
    demand(document_is_real(application), "The form is not a form.");
    application->status = STATUS_EXISTENCE_PROVISIONAL;
}

static void acknowledge_existence(CharacterApplication *application)
{
    demand(application->status == STATUS_EXISTENCE_PROVISIONAL,
           "Existence was not provisionally authorized.");
    const CommitteeMinutes minutes = convene_committee(application);
    demand(minutes.in_favor >= MINIMUM_QUORUM && minutes.against == 0u &&
           minutes.in_favor + minutes.against + minutes.abstentions == COMMITTEE_SIZE,
           "Committee failed to establish the existence of a character.");
    application->status = STATUS_EXISTENCE_RECOGNIZED;
}

static void approve_existence(CharacterApplication *application)
{
    demand(application->status == STATUS_EXISTENCE_RECOGNIZED,
           "The applicant has not been recognized as existing.");
    demand(document_is_real(application), "A seal has lost its meaning.");
    application->status = STATUS_EXISTENCE_APPROVED;
}

static void issue_final_authorization(CharacterApplication *application)
{
    demand(application->status == STATUS_EXISTENCE_APPROVED,
           "Existence must precede permission to print.");
    application->status = STATUS_EXISTENCE_IRREVOCABLY_PRINTABLE;
}

/* Chapter V: Establishing the legal identity of a byte. */
static CharacterApplication begin_application(unsigned char glyph,
                                              unsigned position,
                                              unsigned color,
                                              Department department)
{
    CharacterApplication application = {0};
    application.magic = DOCUMENT_MAGIC;
    application.serial = UINT32_C(100000) + position;
    application.payload = encode_identity(glyph, position);
    application.position = position;
    application.color = color;
    application.department = department;
    application.status = STATUS_NOT_YET_EXISTING;
    application.seal = calculate_seal(&application);
    return application;
}

static uint32_t receipt_for(unsigned char glyph, unsigned position, unsigned color)
{
    return rotate_left_one((uint32_t)glyph ^ bureaucratic_key(position)) ^
           (uint32_t)color;
}

static PrintingPermit issue_printing_permit(const CharacterApplication *application)
{
    demand(application->status == STATUS_EXISTENCE_IRREVOCABLY_PRINTABLE,
           "Unauthorized manifestation of typography.");
    const uint32_t glyph = decode_identity(application->payload, application->position);
    demand(glyph <= UINT32_C(127), "Character has exceeded its jurisdiction.");
    PrintingPermit permit = {0};
    permit.glyph = (unsigned char)glyph;
    permit.color = application->color;
    permit.position = application->position;
    permit.receipt = receipt_for(permit.glyph, permit.position, permit.color);
    return permit;
}

/* Chapter VI: The archive of things we already know. */
static void archive_permit(NationalGreetingArchive *archive, PrintingPermit permit)
{
    demand(archive->count < GREETING_CAPACITY, "The national archive is full.");
    demand(permit.position == archive->count, "A letter has jumped the queue.");
    demand(permit.receipt == receipt_for(permit.glyph, permit.position, permit.color),
           "Receipt for the receipt is missing.");
    archive->permits[archive->count] = permit;
    ++archive->count;
    archive->ledger = rotate_left_one(archive->ledger) ^ permit.receipt;
}

static void audit_national_archive(const NationalGreetingArchive *archive)
{
    uint32_t ledger = 0u;
    demand(archive->count == GREETING_CAPACITY, "Greeting is constitutionally incomplete.");
    for (unsigned i = 0; i < archive->count; ++i) {
        const PrintingPermit *permit = &archive->permits[i];
        demand(permit->position == i, "Archive is suffering from temporal displacement.");
        demand(permit->receipt == receipt_for(permit->glyph, i, permit->color),
               "The auditor requests an audit of the audit.");
        ledger = rotate_left_one(ledger) ^ permit->receipt;
        for (unsigned j = 0; j < i; ++j) {
            demand(archive->permits[j].color != permit->color,
                   "Two characters have applied for the same rainbow.");
        }
    }
    demand(ledger == archive->ledger, "The ledger disagrees with itself.");
}

/* Chapter VII: Twelve independently chartered regional offices.
 * It would have been possible to use a loop. The budget did not allow it.
 */
/* Office 01: Bureau of Capital H.
 * Established exclusively to authorize one character at position 0.
 */
static unsigned char office_01_determine_identity(void)
{
    const unsigned primary_allocation = 85u;
    const unsigned administrative_deduction = 13u;
    const unsigned temporary_surcharge = 7u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 01: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_01_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 196u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 01: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_01_prepare_paperwork(void)
{
    const unsigned char identity = office_01_determine_identity();
    const unsigned color = office_01_establish_chromatic_policy();
    const unsigned jurisdiction = 0u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 01: jurisdiction disputed.");
    return form;
}

static void office_01_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_01_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_01_prepare_paperwork();
    office_01_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 02: Bureau of Lowercase E.
 * Established exclusively to authorize one character at position 1.
 */
static unsigned char office_02_determine_identity(void)
{
    const unsigned primary_allocation = 117u;
    const unsigned administrative_deduction = 16u;
    const unsigned temporary_surcharge = 8u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 02: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_02_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 202u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 02: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_02_prepare_paperwork(void)
{
    const unsigned char identity = office_02_determine_identity();
    const unsigned color = office_02_establish_chromatic_policy();
    const unsigned jurisdiction = 1u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 02: jurisdiction disputed.");
    return form;
}

static void office_02_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_02_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_02_prepare_paperwork();
    office_02_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 03: Bureau of First Lowercase L.
 * Established exclusively to authorize one character at position 2.
 */
static unsigned char office_03_determine_identity(void)
{
    const unsigned primary_allocation = 127u;
    const unsigned administrative_deduction = 19u;
    const unsigned temporary_surcharge = 9u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 03: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_03_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 214u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 03: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_03_prepare_paperwork(void)
{
    const unsigned char identity = office_03_determine_identity();
    const unsigned color = office_03_establish_chromatic_policy();
    const unsigned jurisdiction = 2u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 03: jurisdiction disputed.");
    return form;
}

static void office_03_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_03_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_03_prepare_paperwork();
    office_03_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 04: Bureau of Second Lowercase L.
 * Established exclusively to authorize one character at position 3.
 */
static unsigned char office_04_determine_identity(void)
{
    const unsigned primary_allocation = 130u;
    const unsigned administrative_deduction = 22u;
    const unsigned temporary_surcharge = 10u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 04: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_04_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 226u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 04: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_04_prepare_paperwork(void)
{
    const unsigned char identity = office_04_determine_identity();
    const unsigned color = office_04_establish_chromatic_policy();
    const unsigned jurisdiction = 3u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 04: jurisdiction disputed.");
    return form;
}

static void office_04_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_04_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_04_prepare_paperwork();
    office_04_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 05: Bureau of First Lowercase O.
 * Established exclusively to authorize one character at position 4.
 */
static unsigned char office_05_determine_identity(void)
{
    const unsigned primary_allocation = 136u;
    const unsigned administrative_deduction = 25u;
    const unsigned temporary_surcharge = 11u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 05: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_05_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 154u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 05: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_05_prepare_paperwork(void)
{
    const unsigned char identity = office_05_determine_identity();
    const unsigned color = office_05_establish_chromatic_policy();
    const unsigned jurisdiction = 4u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 05: jurisdiction disputed.");
    return form;
}

static void office_05_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_05_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_05_prepare_paperwork();
    office_05_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 06: Bureau of Strategic Whitespace.
 * Established exclusively to authorize one character at position 5.
 */
static unsigned char office_06_determine_identity(void)
{
    const unsigned primary_allocation = 60u;
    const unsigned administrative_deduction = 28u;
    const unsigned temporary_surcharge = 12u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 06: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_06_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 46u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 06: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_06_prepare_paperwork(void)
{
    const unsigned char identity = office_06_determine_identity();
    const unsigned color = office_06_establish_chromatic_policy();
    const unsigned jurisdiction = 5u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_SPACES);
    demand(form.position == jurisdiction, "Office 06: jurisdiction disputed.");
    return form;
}

static void office_06_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_06_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_06_prepare_paperwork();
    office_06_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 07: Bureau of Capital W.
 * Established exclusively to authorize one character at position 6.
 */
static unsigned char office_07_determine_identity(void)
{
    const unsigned primary_allocation = 118u;
    const unsigned administrative_deduction = 31u;
    const unsigned temporary_surcharge = 13u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 07: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_07_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 51u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 07: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_07_prepare_paperwork(void)
{
    const unsigned char identity = office_07_determine_identity();
    const unsigned color = office_07_establish_chromatic_policy();
    const unsigned jurisdiction = 6u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 07: jurisdiction disputed.");
    return form;
}

static void office_07_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_07_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_07_prepare_paperwork();
    office_07_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 08: Bureau of Second Lowercase O.
 * Established exclusively to authorize one character at position 7.
 */
static unsigned char office_08_determine_identity(void)
{
    const unsigned primary_allocation = 145u;
    const unsigned administrative_deduction = 34u;
    const unsigned temporary_surcharge = 14u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 08: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_08_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 39u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 08: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_08_prepare_paperwork(void)
{
    const unsigned char identity = office_08_determine_identity();
    const unsigned color = office_08_establish_chromatic_policy();
    const unsigned jurisdiction = 7u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 08: jurisdiction disputed.");
    return form;
}

static void office_08_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_08_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_08_prepare_paperwork();
    office_08_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 09: Bureau of Lowercase R.
 * Established exclusively to authorize one character at position 8.
 */
static unsigned char office_09_determine_identity(void)
{
    const unsigned primary_allocation = 151u;
    const unsigned administrative_deduction = 37u;
    const unsigned temporary_surcharge = 15u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 09: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_09_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 63u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 09: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_09_prepare_paperwork(void)
{
    const unsigned char identity = office_09_determine_identity();
    const unsigned color = office_09_establish_chromatic_policy();
    const unsigned jurisdiction = 8u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 09: jurisdiction disputed.");
    return form;
}

static void office_09_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_09_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_09_prepare_paperwork();
    office_09_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 10: Bureau of Third Lowercase L.
 * Established exclusively to authorize one character at position 9.
 */
static unsigned char office_10_determine_identity(void)
{
    const unsigned primary_allocation = 148u;
    const unsigned administrative_deduction = 40u;
    const unsigned temporary_surcharge = 16u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 10: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_10_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 99u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 10: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_10_prepare_paperwork(void)
{
    const unsigned char identity = office_10_determine_identity();
    const unsigned color = office_10_establish_chromatic_policy();
    const unsigned jurisdiction = 9u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 10: jurisdiction disputed.");
    return form;
}

static void office_10_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_10_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_10_prepare_paperwork();
    office_10_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 11: Bureau of Lowercase D.
 * Established exclusively to authorize one character at position 10.
 */
static unsigned char office_11_determine_identity(void)
{
    const unsigned primary_allocation = 143u;
    const unsigned administrative_deduction = 43u;
    const unsigned temporary_surcharge = 17u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 11: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_11_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 201u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 11: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_11_prepare_paperwork(void)
{
    const unsigned char identity = office_11_determine_identity();
    const unsigned color = office_11_establish_chromatic_policy();
    const unsigned jurisdiction = 10u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_LETTERS);
    demand(form.position == jurisdiction, "Office 11: jurisdiction disputed.");
    return form;
}

static void office_11_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_11_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_11_prepare_paperwork();
    office_11_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Office 12: Bureau of Final Exclamation.
 * Established exclusively to authorize one character at position 11.
 */
static unsigned char office_12_determine_identity(void)
{
    const unsigned primary_allocation = 79u;
    const unsigned administrative_deduction = 46u;
    const unsigned temporary_surcharge = 18u;
    unsigned candidate = primary_allocation;

    /* First, collect an unnecessary fee. */
    candidate += temporary_surcharge;

    /* Then refund the fee, subject to the usual paperwork. */
    candidate -= temporary_surcharge;

    /* Reconcile the final budget with the character department. */
    candidate -= administrative_deduction;
    demand(candidate <= 127u, "Office 12: glyph budget exceeded.");
    return (unsigned char)candidate;
}

static unsigned office_12_establish_chromatic_policy(void)
{
    const unsigned approved_palette_index = 207u;
    const unsigned hypothetical_alternative = approved_palette_index ^ 0x55u;
    const unsigned rejected_alternative = hypothetical_alternative ^ 0x55u;
    demand(rejected_alternative == approved_palette_index,
           "Office 12: the rainbow has been nationalized incorrectly.");
    return rejected_alternative;
}

static CharacterApplication office_12_prepare_paperwork(void)
{
    const unsigned char identity = office_12_determine_identity();
    const unsigned color = office_12_establish_chromatic_policy();
    const unsigned jurisdiction = 11u;
    CharacterApplication form = begin_application(identity, jurisdiction,
                                                  color, DEPARTMENT_OF_PUNCTUATION);
    demand(form.position == jurisdiction, "Office 12: jurisdiction disputed.");
    return form;
}

static void office_12_conduct_public_hearing(CharacterApplication *form)
{
    grant_provisional_existence(form);
    acknowledge_existence(form);
    approve_existence(form);
    issue_final_authorization(form);
}

static void office_12_deliver_character(NationalGreetingArchive *archive)
{
    CharacterApplication form = office_12_prepare_paperwork();
    office_12_conduct_public_hearing(&form);
    const PrintingPermit permit = issue_printing_permit(&form);
    archive_permit(archive, permit);
}

/* Chapter VIII: The interdepartmental coordination council. */
static void convene_all_regional_offices(NationalGreetingArchive *archive)
{
    office_01_deliver_character(archive);
    office_02_deliver_character(archive);
    office_03_deliver_character(archive);
    office_04_deliver_character(archive);
    office_05_deliver_character(archive);
    office_06_deliver_character(archive);
    office_07_deliver_character(archive);
    office_08_deliver_character(archive);
    office_09_deliver_character(archive);
    office_10_deliver_character(archive);
    office_11_deliver_character(archive);
    office_12_deliver_character(archive);
    /* This meeting could have been an email. */
}

/* Chapter IX: The Office of Actually Doing the Thing. */
static int make_character_visible(const PrintingPermit *permit)
{
    /* ANSI 256-color foreground selection, glyph, and immediate reset. */
    return printf(ANSI_ESCAPE "38;5;%um%c" ANSI_ESCAPE "0m",
                  permit->color, (int)permit->glyph) < 0 ? 0 : 1;
}

static int release_the_greeting(const NationalGreetingArchive *archive)
{
    for (unsigned i = 0; i < archive->count; ++i) {
        if (!make_character_visible(&archive->permits[i])) {
            return 0;
        }
    }
    return putchar('\n') != EOF && fflush(stdout) == 0;
}

/* Chapter X: In which the program discovers it is, in fact, a program. */
int main(void)
{
    NationalGreetingArchive archive = {0};
    convene_all_regional_offices(&archive);
    audit_national_archive(&archive);

    /* After all that, we finally say hello. */
    return release_the_greeting(&archive) ? EXIT_SUCCESS : EXIT_FAILURE;
}

/*
 * End of the constitutional greeting procedure.
 * Estimated useful work: one greeting.
 * Estimated unnecessary paperwork: all of the above.
 */
