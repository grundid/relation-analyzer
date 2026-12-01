# How to use Dockerfile

Dockerfile in this repository creates Relation Analyzer instance running on port
8080.

This image is based on Tomcat image. The relation search uses an Overpass API
server. The image supports following environment variables:
* `OVERPASS_URL` - Overpass API interpreter URL, by default
  `https://overpass-api.de/api/interpreter`
* `SRTM_DIRECTORY` - directory where SRTM files are available


You can build the image using command:
```
docker build -t relation-analyzer .
```

# Using docker-compose
`docker-compose.yml` provides full environment for Relation Analyzer. It
exposes Relation Analyzer on Docker host port 80. Set `OVERPASS_URL` there to
use another Overpass API server.

To startup your environent use:
```
docker-compose up .
```

Add `-d` option if you want the docker containers to run in background.

If you have updated any files within repository running:
```
docker-compose up --build
```
will update the images if needed and recreate containers if needed.
