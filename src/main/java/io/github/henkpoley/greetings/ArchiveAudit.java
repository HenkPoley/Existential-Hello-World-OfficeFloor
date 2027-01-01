package io.github.henkpoley.greetings;

import net.officefloor.plugin.governance.clazz.Disregard;
import net.officefloor.plugin.governance.clazz.Enforce;
import net.officefloor.plugin.governance.clazz.Govern;

public class ArchiveAudit {
    private NationalArchive archive;

    @Govern
    public void govern(NationalArchive archive) { this.archive = archive; }

    @Enforce
    public void enforce() {
        archive.audit();
    }

    @Disregard
    public void disregard() { if (archive != null) archive.discard(); }
}
