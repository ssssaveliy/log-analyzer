package logs;

import java.util.Collections;
import java.util.List;

public record Statistics(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCodeStat> responseCodes,
        List<RequestPerDateStat> requestsPerDate,
        List<String> uniqueProtocols,
        String filterFromIso,
        String filterToIso) {

    public Statistics(
            List<String> files,
            long totalRequestsCount,
            ResponseSizeStats responseSizeInBytes,
            List<ResourceStat> resources,
            List<ResponseCodeStat> responseCodes,
            List<RequestPerDateStat> requestsPerDate,
            List<String> uniqueProtocols,
            String filterFromIso,
            String filterToIso) {
        this.files = List.copyOf(files);
        this.totalRequestsCount = totalRequestsCount;
        this.responseSizeInBytes = responseSizeInBytes;
        this.resources = List.copyOf(resources);
        this.responseCodes = List.copyOf(responseCodes);
        this.requestsPerDate = List.copyOf(requestsPerDate);
        this.uniqueProtocols = List.copyOf(uniqueProtocols);
        this.filterFromIso = filterFromIso;
        this.filterToIso = filterToIso;
    }

    @Override
    public List<String> files() {
        return Collections.unmodifiableList(files);
    }

    @Override
    public List<ResourceStat> resources() {
        return Collections.unmodifiableList(resources);
    }

    @Override
    public List<ResponseCodeStat> responseCodes() {
        return Collections.unmodifiableList(responseCodes);
    }

    @Override
    public List<RequestPerDateStat> requestsPerDate() {
        return Collections.unmodifiableList(requestsPerDate);
    }

    @Override
    public List<String> uniqueProtocols() {
        return Collections.unmodifiableList(uniqueProtocols);
    }
}
