let currentVideoHistoryId = null;
let currentVideoHistoryPage = 0;
const VIDEO_HISTORY_PAGE_SIZE = 20;

let currentChannelHistoryId = null;
let currentChannelHistoryPage = 0;
const CHANNEL_HISTORY_PAGE_SIZE = 20;

document.addEventListener("DOMContentLoaded", () => {
    setupVideoHistoryEvents();
    setupChannelHistoryEvents();

    // API endpoints
    const API = {
        artists: "/api/artists",
        videos: "/api/videos",
        videoStatistics: "/api/video-statistics",
        channelStatistics: "/api/channel-statistics",
        categories: "/api/categories",
        videoCategories: "/api/video-categories",
        collectionLogs: "/api/collection-logs"
    };

    // Format numbers
    function formatNumber(value) {
        if (value === null || value === undefined) {
            return "N/A";
        }

        return Number(value).toLocaleString();
    }

    // Format UTC dates using the browser's local timezone.
    function formatDate(value) {
        if (!value) {
            return "N/A";
        }

        let timestamp = value;

        // Treat timezone-naive ISO timestamps as UTC.
        if (
            typeof timestamp === "string" &&
            /^\d{4}-\d{2}-\d{2}T/.test(timestamp) &&
            !/(Z|[+-]\d{2}:\d{2})$/i.test(timestamp)
        ) {
            timestamp += "Z";
        }

        const date = new Date(timestamp);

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

    // Create a metric cell with conditional bold formatting
    function createMetricCell(value, changed) {
        const cell = document.createElement("td");
        const text = formatNumber(value);

        if (changed) {
            const strong = document.createElement("strong");
            strong.textContent = text;
            cell.appendChild(strong);
        } else {
            cell.textContent = text;
        }

        return cell;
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
        const tbody = typeof tableId === "string"
        ? document.getElementById(tableId)
        : tableId;

        if (!tbody) {
            return;
        }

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

    // Retrieve paginated API data
    async function fetchPageData(url) {
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(
                `Request failed: ${url} (${response.status})`
            );
        }

        const data = await response.json();

        if (!data || !Array.isArray(data.content)) {
            throw new Error(`Invalid paginated data returned from ${url}`);
        }

        return data;
    }

    // Retrieve a single value from an API endpoint
    async function fetchValue(url) {
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(
                `Request failed: ${url} (${response.status})`
            );
        }
        return await response.json();
    }

    // Sidebar navigation
    function setupSidebarNavigation() {
        const navItems = document.querySelectorAll(".nav-item");
        const sections = document.querySelectorAll(".dashboard-section");

        navItems.forEach(item => {
            item.addEventListener("click", () => {
                const sectionId = item.dataset.section;

                navItems.forEach(navItem => {
                    navItem.classList.remove("active");
                });

                sections.forEach(section => {
                    section.classList.remove("active");
                });

                item.classList.add("active");

                const selectedSection =
                    document.getElementById(sectionId);

                if (selectedSection) {
                    selectedSection.classList.add("active");
                }
            });
        });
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

                row.appendChild(
                    createCell(formatDate(video.publishedAt))
                );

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

    function setupVideoStatisticsSorting() {
        const tableBody = document.getElementById("videoStatisticsTable");
        if (!tableBody) return;
        const table = tableBody.closest("table");
        if (!table) return;
        const headers = table.querySelectorAll("thead th");

        // Sort using the selected column
        function sortTable(columnIndex, direction) {
            const rows = Array.from(tableBody.querySelectorAll("tr"));
            rows.sort((rowA, rowB) => {
                const valueA = rowA.cells[columnIndex]?.textContent.trim() || "";
                const valueB = rowB.cells[columnIndex]?.textContent.trim() || "";

                const numberA = Number(valueA.replace(/,/g, ""));
                const numberB = Number(valueB.replace(/,/g, ""));

                const validA = valueA !== "" && Number.isFinite(numberA);
                const validB = valueB !== "" && Number.isFinite(numberB);

                if (!validA && !validB) return 0;
                if (!validA) return 1;
                if (!validB) return -1;

                return direction === "asc"
                ? numberA - numberB
                : numberB - numberA;
            });

            rows.forEach(row => tableBody.appendChild(row));

            table.dataset.sortColumn = columnIndex;
            table.dataset.sortDirection = direction;
        }

        // Enable sorting for the four statistics columns.
        [4, 5, 6, 7].forEach(columnIndex => {
            const header = headers[columnIndex];
            if (!header) return;

            header.style.cursor = "pointer";
            header.title = "Click to sort";

            header.onclick = () => {
                const currentColumn = Number(table.dataset.sortColumn);
                const currentDirection = table.dataset.sortDirection;

                let newDirection = "desc";

                if (currentColumn === columnIndex) {
                    newDirection = currentDirection === "desc"
                        ? "asc"
                        : "desc";
                }
                sortTable(columnIndex, newDirection);
            };
        });
        // Default sorting: Total Views, highest first.
        sortTable(4, "desc");
    }

    // Load video statistics
    async function loadVideoStatistics() {
        const tableBody = document.getElementById("videoStatisticsTable");

        if (!tableBody) return;

        try {
            const statistics = await fetchData(
                `${API.videoStatistics}/latest`
            );

            const statisticsCount = await fetchValue(`${API.videoStatistics}/count`);

            document.getElementById("videoStatisticsCount").textContent =
                statisticsCount;

            tableBody.innerHTML = "";

            if (!statistics || statistics.length === 0) {
                showTableMessage(tableBody, "No video statistics available.", 10);
                return;
            }

            statistics.forEach(stat => {
                const row = document.createElement("tr");

                row.appendChild(createCell(stat.id));

                row.appendChild(
                    createImageCell(stat.thumbnailUrl, stat.title || "Video")
                );

                row.appendChild(createCell(stat.title || "Unknown"));
                row.appendChild(createCell(stat.artistName || "Unknown"));
                row.appendChild(createCell(formatNumber(stat.totalViews)));
                row.appendChild(createCell(formatNumber(stat.totalLikes)));

                row.appendChild(
                    createCell(
                        stat.viewsToday == null
                            ? "Not available"
                            : formatNumber(stat.viewsToday)
                    )
                );

                row.appendChild(
                    createCell(
                        stat.likesToday == null
                            ? "Not available"
                            : formatNumber(stat.likesToday)
                    )
                );

                row.appendChild(createCell(formatDate(stat.collectedAt)));
                const historyCell = document.createElement("td");

                const historyButton = document.createElement("button");

                historyButton.type = "button";
                historyButton.className = "video-history-btn";
                historyButton.textContent = "View History";

                historyButton.dataset.videoDatabaseId = stat.videoDatabaseId;
                historyButton.dataset.videoTitle = stat.title || "Video";

                historyCell.appendChild(historyButton);
                row.appendChild(historyCell);

                tableBody.appendChild(row);
            });

            setupVideoStatisticsSorting();

        } catch (error) {
            console.error("Error loading video statistics:", error);
            showTableMessage(tableBody, "Failed to load video statistics.", 10);
        }
    }


    async function loadVideoStatisticsHistory(videoDatabaseId, title, page = 0) {

        const historySection = document.getElementById(
            "videoStatisticsHistorySection"
        );

        const historyTable = document.getElementById(
            "videoStatisticsHistoryTable"
        );

        if (!historySection || !historyTable) return;

        currentVideoHistoryId = videoDatabaseId;
        currentVideoHistoryPage = page;

        historySection.hidden = false;

        document.getElementById("videoHistoryTitle").textContent =
            `Statistics History: ${title}`;

        historyTable.innerHTML =
            '<tr><td colspan="4">Loading history...</td></tr>';

        try {
            const endpoint =
                `${API.videoStatistics}/history/${videoDatabaseId}`;

            const [records, totalRecords] = await Promise.all([
                fetchData(
                    `${endpoint}?page=${page}&size=${VIDEO_HISTORY_PAGE_SIZE}`
                ),
                fetchValue(`${endpoint}/count`)
            ]);

            historyTable.innerHTML = "";

            if (!records || records.length === 0) {
                historyTable.innerHTML =
                    '<tr><td colspan="4">No historical records found.</td></tr>';
            } else {

                records.forEach(stat => {

                    const row = document.createElement("tr");

                    row.appendChild(createCell(stat.id));
                    row.appendChild(createMetricCell(
                        stat.viewCount,
                        stat.viewsChanged
                ));
                    row.appendChild(createMetricCell(
                        stat.likeCount,
                        stat.likesChanged
                ));
                    row.appendChild(createCell(formatDate(stat.collectedAt)));

                    historyTable.appendChild(row);
                });
            }

            const totalPages = Math.ceil(
                totalRecords / VIDEO_HISTORY_PAGE_SIZE
            );

            document.getElementById("videoHistoryPageInfo").textContent =
                `Page ${page + 1} of ${Math.max(totalPages, 1)} (${totalRecords} records)`;

            document.getElementById("videoHistoryPreviousBtn").disabled =
                page === 0;

            document.getElementById("videoHistoryNextBtn").disabled =
                page + 1 >= totalPages;

        } catch (error) {

            console.error("Error loading video history:", error);

            historyTable.innerHTML =
                '<tr><td colspan="4">Failed to load history.</td></tr>';
        }
    }

    function setupVideoHistoryEvents() {

        const tableBody = document.getElementById("videoStatisticsTable");

        if (!tableBody) return;

        tableBody.addEventListener("click", event => {

            const button = event.target.closest(".video-history-btn");

            if (!button) return;

            const videoDatabaseId = button.dataset.videoDatabaseId;
            const title = button.dataset.videoTitle;

            loadVideoStatisticsHistory(videoDatabaseId, title, 0);
        });

        document.getElementById("videoHistoryPreviousBtn")
            ?.addEventListener("click", () => {

                if (currentVideoHistoryId && currentVideoHistoryPage > 0) {
                    loadVideoStatisticsHistory(
                        currentVideoHistoryId,
                        document.getElementById("videoHistoryTitle").textContent
                            .replace("Statistics History: ", ""),
                        currentVideoHistoryPage - 1
                    );
                }
            });

        document.getElementById("videoHistoryNextBtn")
            ?.addEventListener("click", () => {

                if (currentVideoHistoryId !== null) {
                    loadVideoStatisticsHistory(
                        currentVideoHistoryId,
                        document.getElementById("videoHistoryTitle").textContent
                            .replace("Statistics History: ", ""),
                        currentVideoHistoryPage + 1
                    );
                }
            });
    }

    function setupChannelStatisticsSorting() {

        const tableBody = document.getElementById("channelStatisticsTable");

        if (!tableBody) return;

        const table = tableBody.closest("table");

        if (!table) return;

        const headers = table.querySelectorAll("thead th");

        function sortTable(columnIndex, direction) {

            const rows = Array.from(tableBody.querySelectorAll("tr"));

            rows.sort((rowA, rowB) => {

                const valueA = rowA.cells[columnIndex]?.textContent.trim() || "";
                const valueB = rowB.cells[columnIndex]?.textContent.trim() || "";

                const numberA = Number(valueA.replace(/,/g, ""));
                const numberB = Number(valueB.replace(/,/g, ""));

                const validA = valueA !== "" && Number.isFinite(numberA);
                const validB = valueB !== "" && Number.isFinite(numberB);

                if (!validA && !validB) return 0;
                if (!validA) return 1;
                if (!validB) return -1;

                return direction === "asc"
                    ? numberA - numberB
                    : numberB - numberA;
            });

            rows.forEach(row => tableBody.appendChild(row));

            table.dataset.sortColumn = columnIndex;
            table.dataset.sortDirection = direction;
        }

        // Subscribers and Channel Views.
        [3, 4].forEach(columnIndex => {

            const header = headers[columnIndex];

            if (!header) return;

            header.style.cursor = "pointer";
            header.title = "Click to sort";

            header.onclick = () => {

                const currentColumn = Number(table.dataset.sortColumn);
                const currentDirection = table.dataset.sortDirection;

                let newDirection = "desc";

                if (currentColumn === columnIndex) {
                    newDirection = currentDirection === "desc"
                        ? "asc"
                        : "desc";
                }

                sortTable(columnIndex, newDirection);
            };
        });

        // Default: Channel Views, highest first.
        sortTable(4, "desc");
    }

    // Load channel statistics
    async function loadChannelStatistics() {

        const tableBody = document.getElementById("channelStatisticsTable");

        if (!tableBody) return;

        try {
            const statistics = await fetchData(
                `${API.channelStatistics}/latest`
            );

            const statisticsCount = await fetchValue(`${API.channelStatistics}/count`);

            document.getElementById("channelStatisticsCount").textContent =
                statisticsCount;

            tableBody.innerHTML = "";

            if (!statistics || statistics.length === 0) {
                showTableMessage(
                    tableBody,
                    "No channel statistics available.",
                    8
                );
                return;
            }

            statistics.forEach(stat => {

                const row = document.createElement("tr");

                row.appendChild(createCell(stat.id));

                row.appendChild(
                    createImageCell(
                        stat.artist?.thumbnailUrl,
                        stat.artist?.channelName || "Artist"
                    )
                );

                row.appendChild(
                    createCell(stat.artist?.channelName || "Unknown")
                );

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
                const historyCell = document.createElement("td");

                const historyButton = document.createElement("button");

                historyButton.type = "button";
                historyButton.className = "channel-history-btn";
                historyButton.textContent = "View History";

                historyButton.dataset.artistId = stat.artist.id;
                historyButton.dataset.artistName =
                    stat.artist?.channelName || "Artist";

                historyCell.appendChild(historyButton);
                row.appendChild(historyCell);

                tableBody.appendChild(row);
            });

            setupChannelStatisticsSorting();

        } catch (error) {
            console.error("Error loading channel statistics:", error);

            showTableMessage(
                tableBody,
                "Failed to load channel statistics.",
                8
            );
        }
    }

    async function loadChannelStatisticsHistory(artistId, artistName, page = 0) {
        const historySection = document.getElementById(
            "channelStatisticsHistorySection"
        );

        const historyTable = document.getElementById(
            "channelStatisticsHistoryTable"
        );

        if (!historySection || !historyTable) return;

        currentChannelHistoryId = artistId;
        currentChannelHistoryPage = page;

        historySection.hidden = false;

        document.getElementById("channelHistoryTitle").textContent =
            `Statistics History: ${artistName}`;

        historyTable.innerHTML =
            '<tr><td colspan="5">Loading history...</td></tr>';

        try {
            const endpoint = 
                `${API.channelStatistics}/history/${artistId}`;
            const [records, totalRecords] = await Promise.all([
                fetchData(
                    `${endpoint}?page=${page}&size=${CHANNEL_HISTORY_PAGE_SIZE}`
                ),
                fetchValue(`${endpoint}/count`)
            ]);
            historyTable.innerHTML = "";

            if (!records || records.length === 0) {
                historyTable.innerHTML = 
                    '<tr><td colspan="5">No historical records found.</td></tr>';
            } else {
                records.forEach(stat => {
                    const row = document.createElement("tr");

                    row.appendChild(createCell(stat.id));
                    row.appendChild(createMetricCell(
                        stat.subscriberCount,
                        stat.subscribersChanged
                ));
                    row.appendChild(createMetricCell(
                        stat.viewCount,
                        stat.viewsChanged
                ));
                    row.appendChild(createMetricCell(
                        stat.videoCount,
                        stat.videosChanged
                ));
                    row.appendChild(createCell(formatDate(stat.collectedAt)));

                    historyTable.appendChild(row);
                });
            }

            const totalPages = Math.ceil(
                totalRecords / CHANNEL_HISTORY_PAGE_SIZE
            );

            document.getElementById("channelHistoryPageInfo").textContent = 
                `Page ${page + 1} of ${Math.max(totalPages, 1)} (${totalRecords} records)`;

                document.getElementById("channelHistoryPreviousBtn").disabled = 
                    page === 0;

                document.getElementById("channelHistoryNextBtn").disabled = 
                    page + 1 >= totalPages;
        } catch (error) {
            console.error("Error loading channel history:", error);
            historyTable.innerHTML = 
                '<tr><td colspan="5">Failed to load history.</td></tr>'
        }
    }

    function setupChannelHistoryEvents() {
        const tableBody = document.getElementById("channelStatisticsTable");
        if (!tableBody) return;
        tableBody.addEventListener("click", event => {
            const button = event.target.closest(".channel-history-btn");
            if (!button) return;
            loadChannelStatisticsHistory(
                button.dataset.artistId,
                button.dataset.artistName,
                0
            );
        });

        document.getElementById("channelHistoryPreviousBtn")
            ?.addEventListener("click", () => {
                if (currentChannelHistoryId !== null
                    && currentChannelHistoryPage > 0
                ) {
                    loadChannelStatisticsHistory(
                        currentChannelHistoryId,
                        document.getElementById("channelHistoryTitle")
                            .textContent.replace("Statistics History: ", ""),
                        currentChannelHistoryPage - 1
                    );
                }
            });

            document.getElementById("channelHistoryNextBtn")
                ?.addEventListener("click", () => {
                    if (currentChannelHistoryId !== null) {
                        loadChannelStatisticsHistory(
                            currentChannelHistoryId,
                            document.getElementById("channelHistoryTitle")
                                .textContent.replace("Statistics History: ", ""),
                            currentChannelHistoryPage + 1
                        );
                    }
                });
    }

    // Load categories
    async function loadCategories() {
        const tableId = "categoriesTable";

        try {
            const categories = await fetchData(API.categories);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            categories.forEach(category => {
                const row = document.createElement("tr");

                row.appendChild(createCell(category.id));
                row.appendChild(createCell(category.name));

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (categories.length === 0) {
                showTableMessage(
                    tableId,
                    "No categories found.",
                    2
                );
            }

        } catch (error) {
            console.error("Categories loading error:", error);

            showTableMessage(
                tableId,
                "Unable to load categories.",
                2
            );
        }
    }

    // Load video-category assignments
    async function loadVideoCategories() {
        const tableId = "videoCategoriesTable";

        try {
            const assignments = await fetchData(API.videoCategories);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            assignments.forEach(assignment => {
                const row = document.createElement("tr");

                row.appendChild(
                    createCell(assignment.video?.title)
                );

                row.appendChild(
                    createCell(assignment.category?.name)
                );

                const actionCell = document.createElement("td");
                const deleteButton = document.createElement("button");

                deleteButton.type = "button";
                deleteButton.className = "delete-video-category-btn";
                deleteButton.textContent = "Delete";

                deleteButton.dataset.videoId = assignment.video?.id;
                deleteButton.dataset.categoryId = assignment.category?.id;

                actionCell.appendChild(deleteButton);
                row.appendChild(actionCell);

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (assignments.length === 0) {
                showTableMessage(
                    tableId,
                    "No video-category assignments found.",
                    3
                );
            }

        } catch (error) {
            console.error("Video categories loading error:", error);

            showTableMessage(
                tableId,
                "Unable to load video-category assignments.",
                3
            );
        }
    }

    // Manage video-category assignments
    function setupVideoCategoryAssignment() {

        const videoSelect = document.getElementById("categoryVideoSelect");
        const checkboxContainer = document.getElementById("categoryCheckboxes");
        const saveButton = document.getElementById("saveVideoCategoriesBtn");
        const message = document.getElementById("categoryAssignmentMessage");
        const assignmentsTable = document.getElementById("videoCategoriesTable");

        if (
            !videoSelect ||
            !checkboxContainer ||
            !saveButton ||
            !message ||
            !assignmentsTable
        ) {
            return;
        }

        const searchInput = document.getElementById("categoryVideoSearch");
        const loadMoreButton = document.getElementById("categoryVideoLoadMore");

        let currentPage = 0;
        let totalPages = 0;
        let currentSearch = "";
        let isLoadingVideos = false;

        // Load categories and the first page of videos
        async function loadAssignmentOptions() {

            try {
                const categories = await fetchData(API.categories);

                checkboxContainer.replaceChildren();

                if (categories.length === 0) {
                    checkboxContainer.textContent = "No categories available.";
                } else {
                    categories.forEach(category => {

                        const label = document.createElement("label");
                        const checkbox = document.createElement("input");

                        checkbox.type = "checkbox";
                        checkbox.className = "video-category-checkbox"
                        checkbox.value = category.id;

                        label.appendChild(checkbox);
                        label.appendChild(
                            document.createTextNode(`${category.name}`)
                        );

                        checkboxContainer.appendChild(label);
                        checkboxContainer.appendChild(
                            document.createElement("br")
                        );
                    });
                }

                await loadVideosPage(true);
            } catch (error) {
                console.error("Category assignment options error:", error);

                videoSelect.innerHTML = 
                    '<option value="">Unable to load videos</option>';

                checkboxContainer.textContent = 
                    "Unable to load categories.";
            }
        }

        // Load one page of searchable videos
        async function loadVideosPage(reset = false) {

            if (isLoadingVideos) {
                return;
            }

            isLoadingVideos = true;

            if (loadMoreButton) {
                loadMoreButton.disabled = true;
                loadMoreButton.textContent = "Loading...";
            }

            try {
                if (reset) {
                    currentPage = 0;
                    totalPages = 0;

                    videoSelect.replaceChildren();

                    const defaultOption = document.createElement("option");
                    defaultOption.value = "";
                    defaultOption.textContent = "Select a music video";

                    videoSelect.appendChild(defaultOption);
                }

                const params = new URLSearchParams({
                    query: currentSearch,
                    page: currentPage,
                    size: 20
                });

                const result = await fetchPageData(
                    `${API.videos}/search?${params.toString()}`
                );

                result.content.forEach(video => {

                    const option = document.createElement("option");

                    option.value = video.id;
                    option.textContent = 
                        `${video.title} - ${video.artist?.channelName || "Unknown artist"}`;

                    videoSelect.appendChild(option);
                });

                totalPages = result.totalPages;

                if (loadMoreButton) {
                    loadMoreButton.style.display = 
                        currentPage + 1 < totalPages ? "block" : "none";
                }
            } catch (error) {
                console.error("Video search error:", error);

                if (reset) {
                    videoSelect.innerHTML = 
                        '<option value="">Unable to load videos</option>'
                }
            } finally {
                isLoadingVideos = false;

                if (loadMoreButton) {
                    loadMoreButton.disabled = false;
                    loadMoreButton.textContent = "Load More Videos";
                }
            }
        }

        // Display existing assignments for the selected video
        async function loadSelectedVideoCategories() {

            const videoId = videoSelect.value;

            const checkboxes = checkboxContainer.querySelectorAll(
                ".video-category-checkbox"
            );

            checkboxes.forEach(checkbox => {
                checkbox.checked = false;
            });

            message.textContent = "";

            if (!videoId) {
                return;
            }

            try {
                const assignments = await fetchData(API.videoCategories);

                const assignedCategoryIds = assignments
                    .filter(assignment =>
                        String(assignment.video?.id) === String(videoId)
                    )
                    .map(assignment =>
                        String(assignment.category?.id)
                    );

                checkboxes.forEach(checkbox => {
                    checkbox.checked = assignedCategoryIds.includes(
                        String(checkbox.value)
                    );
                });

            } catch (error) {
                console.error("Selected video categories error:", error);

                message.textContent =
                    "Unable to load existing category assignments.";
            }
        }

        // Search videos as the administrator types
        if (searchInput) {
            let searchTimeout;

            searchInput.addEventListener("input", () => {

                clearTimeout(searchTimeout);

                searchTimeout = setTimeout(async () => {

                    currentSearch = searchInput.value.trim();

                    // Clear the previous selection and its checkboxes
                    videoSelect.value = "";

                    checkboxContainer.querySelectorAll(
                        ".video-category-checkbox"
                    ).forEach(checkbox => {
                        checkbox.checked = false;
                    });

                    message.textContent = "";

                    await loadVideosPage(true);
                }, 400);
            });
        }

        // Load the next page of videos
        if (loadMoreButton) {
            loadMoreButton.addEventListener("click", async () => {

                if (currentPage + 1 >= totalPages) {
                    return;
                }

                currentPage++;

                await loadVideosPage(false);
            });
        }

        // Update checkboxes when the administrator selects a video
        videoSelect.addEventListener("change", () => {
            loadSelectedVideoCategories();
        });

        // Save category assignments
        saveButton.addEventListener("click", async () => {

            const videoId = videoSelect.value;

            if (!videoId) {
                message.textContent = "Please select a music video.";
                return;
            }

            const selectedCategoryIds = Array.from(
                checkboxContainer.querySelectorAll(
                    ".video-category-checkbox:checked"
                )
            ).map(checkbox => String(checkbox.value));

            const originalText = saveButton.textContent;

            saveButton.disabled = true;
            saveButton.textContent = "Saving...";
            message.textContent = "";

            try {
                // Retrieve current assignments for this video
                const assignments = await fetchData(API.videoCategories);

                const currentAssignments = assignments.filter(
                    assignment =>
                        String(assignment.video?.id) === String(videoId)
                );

                const currentCategoryIds = currentAssignments.map(
                    assignment => String(assignment.category?.id)
                );

                // Identify new assignments
                const categoriesToAdd = selectedCategoryIds.filter(
                    categoryId =>
                        !currentCategoryIds.includes(categoryId)
                );

                // Identify assignments that should be removed
                const assignmentsToRemove = currentAssignments.filter(
                    assignment =>
                        !selectedCategoryIds.includes(
                            String(assignment.category?.id)
                        )
                );

                // Create new assignments
                for (const categoryId of categoriesToAdd) {

                    const response = await fetch(API.videoCategories, {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json"
                        },
                        body: JSON.stringify({
                            video: {
                                id: Number(videoId)
                            },
                            category: {
                                id: Number(categoryId)
                            }
                        })
                    });

                    if (!response.ok) {
                        throw new Error(
                            `Unable to assign category ${categoryId}.`
                        );
                    }
                }

                // Remove assignments that were unchecked
                for (const assignment of assignmentsToRemove) {

                    const categoryId = assignment.category?.id;

                    const response = await fetch(
                        `${API.videoCategories}/${videoId}/${categoryId}`,
                        {
                            method: "DELETE"
                        }
                    );

                    if (!response.ok) {
                        throw new Error(
                            `Unable to remove category ${categoryId}.`
                        );
                    }
                }

                await loadVideoCategories();
                await loadSelectedVideoCategories();

                message.textContent =
                    "Video categories saved successfully.";

            } catch (error) {
                console.error("Saving video categories error:", error);

                message.textContent =
                    "Unable to save all category assignments. Please refresh and check the assignments.";

                await loadVideoCategories();
                await loadSelectedVideoCategories();

            } finally {
                saveButton.disabled = false;
                saveButton.textContent = originalText;
            }
        });

        // Delete an assignment from the assignments table
        assignmentsTable.addEventListener("click", async event => {

            const button = event.target.closest(
                ".delete-video-category-btn"
            );

            if (!button) {
                return;
            }

            const videoId = button.dataset.videoId;
            const categoryId = button.dataset.categoryId;

            if (!videoId || !categoryId) {
                return;
            }

            if (!confirm("Remove this category assignment?")) {
                return;
            }

            button.disabled = true;

            try {
                const response = await fetch(
                    `${API.videoCategories}/${videoId}/${categoryId}`,
                    {
                        method: "DELETE"
                    }
                );

                if (!response.ok) {
                    throw new Error(
                        `Delete request failed (${response.status})`
                    );
                }

                await loadVideoCategories();

                if (String(videoSelect.value) === String(videoId)) {
                    await loadSelectedVideoCategories();
                }

                message.textContent =
                    "Category assignment removed successfully.";

            } catch (error) {
                console.error("Deleting video category error:", error);

                message.textContent =
                    "Unable to remove this category assignment.";

                button.disabled = false;
            }
        });

        // Initial loading
        loadAssignmentOptions();
    }

    // Load collection logs
    async function loadCollectionLogs() {
        const tableId = "collectionLogsTable";

        try {
            const logs = await fetchData(API.collectionLogs);

            const tbody = document.getElementById(tableId);
            const fragment = document.createDocumentFragment();

            logs.forEach(log => {
                const row = document.createElement("tr");

                row.appendChild(createCell(log.id));

                row.appendChild(
                    createCell(formatDate(log.startedAt))
                );

                row.appendChild(
                    createCell(formatDate(log.completedAt))
                );

                row.appendChild(createCell(log.status));
                row.appendChild(createCell(log.errorMessage));

                fragment.appendChild(row);
            });

            tbody.replaceChildren(fragment);

            if (logs.length === 0) {
                showTableMessage(
                    tableId,
                    "No collection logs found.",
                    5
                );
            }

        } catch (error) {
            console.error("Collection logs loading error:", error);

            showTableMessage(
                tableId,
                "Unable to load collection logs.",
                5
            );
        }
    }

    // Manually collect channel statistics
    function setupChannelStatisticsCollection() {
        const button = document.getElementById(
            "collectChannelStatisticsBtn"
        );

        if (!button) {
            return;
        }

        button.addEventListener("click", async () => {
            const originalText = button.textContent;

            button.disabled = true;
            button.textContent = "Collecting...";

            try {
                const response = await fetch(
                    `${API.channelStatistics}/collect`,
                    {
                        method: "POST"
                    }
                );

                if (!response.ok) {
                    throw new Error(
                        `Collection request failed (${response.status})`
                    );
                }

                await loadChannelStatistics();

                alert("Channel statistics collection completed.");

            } catch (error) {
                console.error(
                    "Channel statistics collection error:",
                    error
                );

                alert(
                    "Unable to collect channel statistics. Check the server logs."
                );

            } finally {
                button.disabled = false;
                button.textContent = originalText;
            }
        });
    }

    // Initialize dashboard
    setupSidebarNavigation();
    setupVideoCategoryAssignment();

    loadArtists();
    loadVideos();
    loadVideoStatistics();
    loadChannelStatistics();
    loadCategories();
    loadVideoCategories();
    loadCollectionLogs();

    setupChannelStatisticsCollection();

});
