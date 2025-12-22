package logs.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
        String filterToIso,
        @JsonIgnore boolean datesCollected) {

    public Statistics(
            List<String> files,
            long totalRequestsCount,
            ResponseSizeStats responseSizeInBytes,
            List<ResourceStat> resources,
            List<ResponseCodeStat> responseCodes,
            List<RequestPerDateStat> requestsPerDate,
            List<String> uniqueProtocols,
            String filterFromIso,
            String filterToIso,
            boolean datesCollected) {

        this.files = safeList(files);
        this.totalRequestsCount = totalRequestsCount;
        this.responseSizeInBytes = responseSizeInBytes;
        this.resources = safeList(resources);
        this.responseCodes = safeList(responseCodes);
        this.requestsPerDate = safeList(requestsPerDate);
        this.uniqueProtocols = safeList(uniqueProtocols);
        this.filterFromIso = filterFromIso;
        this.filterToIso = filterToIso;
        this.datesCollected = datesCollected;
    }

    private static <T> List<T> safeList(List<T> list) {
        return list == null ? List.of() : List.copyOf(list);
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

    @JsonIgnore
    @Override
    public boolean datesCollected() {
        return datesCollected;
    }
}
