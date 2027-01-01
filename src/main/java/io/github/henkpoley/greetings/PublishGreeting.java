package io.github.henkpoley.greetings;

import java.io.IOException;

public class PublishGreeting {
    public void publish(Request request, NationalArchive archive) throws IOException {
        var permits = archive.certifiedPermits();
        if (request.minutes() != null) {
            new MinutesClerk(request.minutes()).record(permits, archive.certifiedLedger());
        }
        new PrintingOffice(request.output()).publish(permits);
    }
}
