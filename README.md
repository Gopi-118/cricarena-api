"# cricarena-api" 

## Run with Docker

Build the image from the repository root:

```shell
docker build -t cricarena-api .
```

Set `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` in your shell (or provide an AWS IAM role), then start the API:

```shell
docker run -d --name cricarena-api -p 8080:8080 -e MONGODB_URI=mongodb://host.docker.internal:27017/CricArena -e AWS_ACCESS_KEY_ID -e AWS_SECRET_ACCESS_KEY cricarena-api
```

The MongoDB URI defaults to localhost for non-container runs. Override `MONGODB_URI` with the address reachable from the container in other environments. View application logs with:

```shell
docker logs -f cricarena-api
```"
