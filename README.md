# Image Upload & Search

Spring Boot app that lets you upload images to S3 via presigned URLs, index them with Rekognition labels, store metadata in DynamoDB, and search by label with browser thumbnails via presigned GETs.

## Features
- Presigned PUT to S3 (no file data through the backend)
- Rekognition `DetectLabels` with configurable confidence threshold
- DynamoDB metadata store (imageId, s3Key, labels, timestamp)
- Label search API + simple frontend at `/` with previews

## Prerequisites
- Java 17
- AWS account and IAM principal with S3/Rekognition/DynamoDB permissions
- S3 bucket (private) and DynamoDB table (PK: `imageId` String) in the same region

## Config
Environment variables (or `.env` loaded into your shell):
- `AWS_REGION` (e.g., `us-east-1`)
- `AWS_BUCKET_NAME` (e.g., `bucket-name`)
- `AWS_DDB_TABLE` (e.g., `dynamo-images`)
- `AWS_UPLOAD_TTL` (default `PT15M`) — presign lifetime
- `AWS_REKOG_MIN_CONFIDENCE` (default `75`)
- Credentials via `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY` / `AWS_SESSION_TOKEN` **or** `AWS_PROFILE` **or** instance role

## AWS Permissions (example policy)
Adjust ARNs for your account/region:
```json
{
  "Version": "2012-10-17",
  "Statement": [
    { "Effect": "Allow", "Action": "rekognition:DetectLabels", "Resource": "*" },
    { "Effect": "Allow", "Action": [ "s3:PutObject", "s3:GetObject", "s3:HeadObject" ], "Resource": "arn:aws:s3:::tuki-aws/*" },
    { "Effect": "Allow", "Action": [ "dynamodb:PutItem", "dynamodb:Scan", "dynamodb:DescribeTable" ], "Resource": "arn:aws:dynamodb:us-east-1:YOUR_ACCOUNT_ID:table/tuki-images" },
    { "Effect": "Allow", "Action": "sts:GetCallerIdentity", "Resource": "*" }
  ]
}
```

## S3 CORS (for browser uploads)
Configure on the bucket (Permissions → CORS):
```json
[
  {
    "AllowedHeaders": ["*"],
    "AllowedMethods": ["PUT", "GET", "HEAD", "POST"],
    "AllowedOrigins": ["http://localhost:8080"],
    "ExposeHeaders": ["ETag"]
  }
]
```

## Run
```powershell
# Load .env into PowerShell env vars (optional)
Get-Content .env | ForEach-Object {
  if ($_ -match '^(.*?)=(.*)$' -and -not $_.StartsWith('#')) {
    set-item -Path "env:$($matches[1])" -Value $matches[2]
  }
}

mvnw.cmd spring-boot:run
```
Open `http://localhost:8080/`.

## API
- `POST /api/images/presign?contentType=image/jpeg` → `{ imageId, s3Key, uploadUrl, expiresInSeconds }`
- `POST /api/images/index` body `{ "imageId": "...", "s3Key": "..." }` → runs Rekognition + stores item
- `GET /api/images/search?q=cat` → list with labels + presigned `viewUrl`

## Frontend
`src/main/resources/static/index.html` + `style.css` — upload, index, search, and preview images. Served automatically at `/`.
