document.addEventListener("DOMContentLoaded", () => {
    // API endpoints
    const API = {
        artists: "/api/artists",
        videos: "/api/videos",
        videoStatistics: "/api/video-statistics",
        channelStatistics: "/api/channel-statistics"
    };

    // Format numbers
    function formatNumber(value) {
        if (value == null || value === undefined) {
            return "N/A";
        }
        return Number(value).toLocaleString();
    }
})