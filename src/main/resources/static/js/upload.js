document.addEventListener("DOMContentLoaded", function () {
    const uploadForm = document.getElementById("uploadForm");
    const uploadStatus = document.getElementById("uploadStatus");

    if (uploadForm) {
        uploadForm.addEventListener("submit", async function (event) {
            event.preventDefault();

            const formData = new FormData(uploadForm);
            uploadStatus.innerHTML = "Uploading video...";

            try {
                const response = await fetch("/videos/upload", {
                    method: "POST",
                    body: formData
                });

                const result = await response.json();

                if (response.ok) {
                    uploadStatus.innerHTML = result.message;
                    setTimeout(() => {
                        window.location.reload();
                    }, 1000);
                } else {
                    uploadStatus.innerHTML = result.message || "Upload failed.";
                }
            } catch (error) {
                uploadStatus.innerHTML = "Error uploading video.";
                console.error(error);
            }
        });
    }

    function hasProcessingRows() {
        const rows = document.querySelectorAll("#videoTable tbody tr[data-status]");
        for (const row of rows) {
            if (row.getAttribute("data-status") === "PROCESSING") {
                return true;
            }
        }
        return false;
    }

    if (hasProcessingRows()) {
        setInterval(async function () {
            try {
                const response = await fetch("/videos/all");
                const videos = await response.json();

                const stillProcessing = videos.some(video => video.status === "PROCESSING");
                if (!stillProcessing) {
                    window.location.reload();
                }
            } catch (error) {
                console.error("Failed to refresh video status", error);
            }
        }, 5000);
    }
});