package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.IrrevocablyPrintable;
import net.officefloor.plugin.section.clazz.Parameter;

public class IssuePermit {
    public void issue(@Parameter IrrevocablyPrintable applicant) {
        applicant.issuePermit();
    }
}
