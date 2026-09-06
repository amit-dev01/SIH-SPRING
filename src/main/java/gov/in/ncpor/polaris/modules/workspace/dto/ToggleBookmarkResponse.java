package gov.in.ncpor.polaris.modules.workspace.dto;

public record ToggleBookmarkResponse(
        boolean bookmarked,
        String message,
        BookmarkResponse bookmark
) {}
