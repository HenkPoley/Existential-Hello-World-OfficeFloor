package io.github.henkpoley.greetings;

import java.util.ArrayList;

import io.github.henkpoley.greetings.Paperwork.Permit;

public class FilePermits {
    public void file(Request request, NationalArchive archive)
            throws MotionRejectedException, RegionFailedException {
        request.replies().requireNoVeto();
        var permits = new ArrayList<Permit>();
        for (Bureau bureau : Bureau.IN_GREETING_ORDER) permits.add(request.replies().permitFrom(bureau));
        permits.forEach(archive::file);
    }
}
