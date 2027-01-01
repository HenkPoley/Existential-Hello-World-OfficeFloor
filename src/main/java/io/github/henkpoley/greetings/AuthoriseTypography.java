package io.github.henkpoley.greetings;

import io.github.henkpoley.greetings.Paperwork.Approved;
import io.github.henkpoley.greetings.Paperwork.IrrevocablyPrintable;
import net.officefloor.plugin.section.clazz.Parameter;

public class AuthoriseTypography {
    public IrrevocablyPrintable authorise(@Parameter Approved applicant) {
        return applicant.authorise();
    }
}
