
const weatherForm = document.getElementById('weatherForm');
const cityInput = document.getElementById('city');
const errorMsg = document.getElementById('errorMsg');
const loadingMsg = document.getElementById('loadingMsg');
const results = document.getElementById('results');
const resIcon = document.getElementById('res-icon');

function setLoading(isLoading) {
    loadingMsg.style.display = isLoading ? 'block' : 'none';
    weatherForm.querySelector('button').disabled = isLoading;
    cityInput.disabled = isLoading;
}

function setError(message) {
    errorMsg.textContent = message;
    errorMsg.style.display = 'block';
}

function hideError() {
    errorMsg.style.display = 'none';
}

function weatherIconUrl(iconCode) {
    return 'https://openweathermap.org/img/wn/' + iconCode + '@2x.png';
}

weatherForm.addEventListener('submit', function(event) {
    event.preventDefault();

    const city = cityInput.value.trim();
    if (!city) {
        setError('Please enter the name of a place.');
        results.hidden = true;
        return;
    }

    hideError();
    setLoading(true);

    fetch('/weather?city=' + encodeURIComponent(city))
        .then(function(resp) {
            return resp.json().then(function(payload) {
                return { ok: resp.ok, status: resp.status, payload: payload };
            });
        })
        .then(function(result) {
            if (!result.ok || result.payload.error) {
                throw new Error(result.payload.error || 'Unable to retrieve forecast');
            }

            const data = result.payload;
            document.getElementById('res-city').textContent = data.city;
            document.getElementById('res-description').textContent = data.description;
            document.getElementById('res-date').textContent = data.date;
            document.getElementById('res-badge').textContent = data.condition;
            document.getElementById('res-temp').textContent = Math.round(data.temperatureC);
            document.getElementById('res-feels').textContent = Math.round(data.feelsLikeC) + ' °C';
            document.getElementById('res-humidity').textContent = data.humidity + ' %';
            document.getElementById('res-wind').textContent = data.windSpeed + ' m/s';
            document.getElementById('res-visibility').textContent = data.visibilityKm + ' km';
            document.getElementById('res-pressure').textContent = data.pressure + ' hPa';
            document.getElementById('res-clouds').textContent = data.cloudCover + ' %';
            document.getElementById('res-time').textContent = data.time;

            if (data.icon) {
                resIcon.src = weatherIconUrl(data.icon);
                resIcon.hidden = false;
            } else {
                resIcon.hidden = true;
            }

            // show city local time if timezoneOffset provided
            if (data.timezoneOffset !== undefined) {
                const tz = Number(data.timezoneOffset);
                const cityDate = new Date((Date.now()) + tz * 1000 - (new Date().getTimezoneOffset() * 60000));
                document.getElementById('res-date').textContent = cityDate.toLocaleString();
            }

            // update compass using wind direction if available
            if (data.windDirection !== undefined) {
                const deg = Number(data.windDirection);
                rotateCompass(deg);
                document.getElementById('compass-status').textContent = 'Wind from ' + deg + '°';
                document.getElementById('compass-deg').textContent = deg + '°';
            }

            // ensure IST clock runs
            updateISTClock();

            results.hidden = false;
        })
        .catch(function(err) {
            setError(err.message || 'Failed to fetch weather');
            results.hidden = true;
            console.error(err);
        })
        .finally(function() {
            setLoading(false);
        });
});

// IST Clock
function updateISTClock() {
    const now = new Date();
    // IST is UTC+5:30
    const utc = now.getTime() + (now.getTimezoneOffset() * 60000);
    const ist = new Date(utc + (5.5 * 60 * 60 * 1000));
    const hhmm = ist.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit', hour12: false});
    const full = ist.toLocaleDateString('en-GB', {weekday: 'short', year:'numeric', month:'short', day:'numeric'});
    const el = document.getElementById('ist-time');
    const elDate = document.getElementById('ist-date');
    if (el) el.textContent = hhmm + ' IST';
    if (elDate) elDate.textContent = full;
}
setInterval(updateISTClock, 1000);
updateISTClock();

// Compass implementation
function rotateCompass(deg) {
    const pointer = document.getElementById('compass-pointer');
    if (!pointer) return;
    // pointer points to wind direction (from where the wind is blowing). We'll rotate so arrow points to that bearing.
    pointer.style.transform = 'rotate(' + deg + 'deg)';
}

// Try device orientation first
if (window.DeviceOrientationEvent) {
    window.addEventListener('deviceorientationabsolute' in window ? 'deviceorientationabsolute' : 'deviceorientation', function(e) {
        const alpha = e.alpha;
        if (alpha !== null && !isNaN(alpha)) {
            // alpha is degrees relative to North
            const deg = Math.round(alpha);
            rotateCompass(deg);
            document.getElementById('compass-status').textContent = 'Heading ' + deg + '°';
            document.getElementById('compass-deg').textContent = deg + '°';
        }
    }, true);
}