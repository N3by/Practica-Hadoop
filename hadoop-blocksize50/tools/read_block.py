import requests
from urllib.parse import urlparse, urlunparse

HDFS_PATH = "/user/mateo/input/movies_dataset.csv"
BLOCK_SIZE = 50 * 1024 * 1024
BLOCK_INDEX = 1  # ajusta a 0, 1, 2 según el bloque que quieras leer

offset = BLOCK_INDEX * BLOCK_SIZE
length = BLOCK_SIZE

base_url = f"http://localhost:9870/webhdfs/v1{HDFS_PATH}"
params = {
    "op": "OPEN",
    "offset": str(offset),
    "length": str(length),
}

initial = requests.get(
    base_url,
    params=params,
    stream=False,
    allow_redirects=False,
    timeout=30,
)

if initial.status_code in (301, 302, 307, 308) and "Location" in initial.headers:
    redirect = urlparse(initial.headers["Location"])
    host = "localhost"
    port = redirect.port or 9870
    rewritten = redirect._replace(netloc=f"{host}:{port}")
    target_url = urlunparse(rewritten)
    response = requests.get(target_url, stream=True, timeout=60)
    response.raise_for_status()
else:
    initial.raise_for_status()
    response = initial

def iter_full_lines(resp_iter):
    started = False
    for raw in resp_iter:
        line = raw.decode("utf-8", errors="ignore")
        if not started:
            started = True
            continue  # descarta la primera línea si viene incompleta
        yield line

for i, line in enumerate(iter_full_lines(response.iter_lines())):
    print(line.rstrip("\n"))
    if i >= 19:
        break
