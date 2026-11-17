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
        if (value === null || value === undefined) {
            return "N/A";
        }
        return Number(value).toLocaleString();
    }

    // Format dates
    function formatDate(value) {
        if (!value) {
            return "N/A";
        }
        const date = new Date(value);
        return isNaN(date.getTime())
            ? value
            : date.toLocaleString();
    }

    // Create a normal table cell
    function createCell(value) {
        const td = document.createElement("td");
        td.textContent = value ?? "N/A";
        return td;
    }

    // Create an image cell
    function createImageCell(url, alt, width = 100, height = 56) {
        const td = document.createElement("td");

        if (url) {
            const img = document.createElement("img");

            img.src = url;
            img.alt = alt || "Thumbnail";
            img.width = width;
            img.height = height;
            img.loading = "lazy";

            img.onerror = () => {
                img.remove();
                td.textContent = "No thumbnail";
            };

            td.appendChild(img);
        } else {
            td.textContent = "No thumbnail";
        }

        return td;
    }

    // Display errors inside a table
    function showTableMessage(tableId, message, columnCount) {
        const tbody = document.getElementById(tableId);

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = columnCount;
        cell.textContent = message;

        row.appendChild(cell);
        tbody.replaceChildren(row);
    }

    // Retrieve API data
    async function fetchData(url) {
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(
                `Request failed: ${url} (${response.status})`
            );
        }

        const data = await response.json();

        if (!Array.isArray(data)) {
            throw new Error(`Invalid data returned from ${url}`);
        }

        return data;
    }

    // Load artists
    async function loadArtists() {
        const tableId = "artistsTable";

        try {
            const artists = await fetchData(API.artists);

            document.getElementById("artistCount").textContent =
                formatNumber(artists.length);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            artists.forEach(artist => {
                const row = document.createElement("tr");

                row.appendChild(createCell(artist.id));

                row.appendChild(
                    createImageCell(
                        artist.thumbnailUrl,
                        artist.channelName,
                        60,
                        60
                    )
                );

                row.appendChild(createCell(artist.channelName));
                row.appendChild(createCell(artist.channelId));

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (artists.length === 0) {
                showTableMessage(tableId, "No artists found.", 4);
            }

        } catch (error) {
            console.error("Artists loading error:", error);

            document.getElementById("artistCount").textContent =
                "Unavailable";

            showTableMessage(
                tableId,
                "Unable to load artists.",
                4
            );
        }
    }

    // Load videos
    async function loadVideos() {
        const tableId = "videosTable";

        try {
            const videos = await fetchData(API.videos);

            document.getElementById("videoCount").textContent =
                formatNumber(videos.length);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            videos.forEach(video => {
                const row = document.createElement("tr");

                row.appendChild(createCell(video.id));

                row.appendChild(
                    createImageCell(
                        video.thumbnailUrl,
                        video.title,
                        100,
                        56
                    )
                );

                row.appendChild(createCell(video.title));
                row.appendChild(
                    createCell(video.artist?.channelName)
                );
                row.appendChild(createCell(video.videoId));
                row.appendChild(createCell(formatDate(video.publishedAt)));

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (videos.length === 0) {
                showTableMessage(tableId, "No videos found.", 6);
            }

        } catch (error) {
            console.error("Videos loading error:", error);

            document.getElementById("videoCount").textContent =
                "Unavailable";

            showTableMessage(
                tableId,
                "Unable to load videos.",
                6
            );
        }
    }

    // Load video statistics
    async function loadVideoStatistics() {
        const tableId = "videoStatisticsTable";

        try {
            const statistics = await fetchData(API.videoStatistics);

            document.getElementById(
                "videoStatisticsCount"
            ).textContent = formatNumber(statistics.length);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            statistics.forEach(stat => {
                const video = stat.video || {};
                const row = document.createElement("tr");

                row.appendChild(createCell(stat.id));

                row.appendChild(
                    createImageCell(
                        video.thumbnailUrl,
                        video.title,
                        100,
                        56
                    )
                );

                row.appendChild(createCell(video.title));
                row.appendChild(createCell(formatNumber(stat.viewCount)));
                row.appendChild(createCell(formatNumber(stat.likeCount)));
                row.appendChild(createCell(formatDate(stat.collectedAt)));

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (statistics.length === 0) {
                showTableMessage(
                    tableId,
                    "No video statistics found.",
                    6
                );
            }

        } catch (error) {
            console.error("Video statistics loading error:", error);

            document.getElementById(
                "videoStatisticsCount"
            ).textContent = "Unavailable";

            showTableMessage(
                tableId,
                "Unable to load video statistics.",
                6
            );
        }
    }

    // Load channel statistics
    async function loadChannelStatistics() {
        const tableId = "channelStatisticsTable";

        try {
            const statistics = await fetchData(API.channelStatistics);

            document.getElementById(
                "channelStatisticsCount"
            ).textContent = formatNumber(statistics.length);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            statistics.forEach(stat => {
                const artist = stat.artist || {};
                const row = document.createElement("tr");

                row.appendChild(createCell(stat.id));

                row.appendChild(
                    createImageCell(
                        artist.thumbnailUrl,
                        artist.channelName,
                        60,
                        60
                    )
                );

                row.appendChild(createCell(artist.channelName));

                row.appendChild(
                    createCell(formatNumber(stat.subscriberCount))
                );

                row.appendChild(
                    createCell(formatNumber(stat.viewCount))
                );

                row.appendChild(
                    createCell(formatNumber(stat.videoCount))
                );

                row.appendChild(
                    createCell(formatDate(stat.collectedAt))
                );

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (statistics.length === 0) {
                showTableMessage(
                    tableId,
                    "No channel statistics found.",
                    7
                );
            }

        } catch (error) {
            console.error("Channel statistics loading error:", error);

            document.getElementById(
                "channelStatisticsCount"
            ).textContent = "Unavailable";

            showTableMessage(
                tableId,
                "Unable to load channel statistics.",
                7
            );
        }
    }

    // Load all dashboard data
    loadArtists();
    loadVideos();
    loadVideoStatistics();
    loadChannelStatistics();

});
