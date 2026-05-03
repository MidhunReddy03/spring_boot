import json


def lambda_handler(event, context):
    records = event.get("Records", [])
    for record in records:
        sns = record.get("Sns", {})
        message = sns.get("Message", "{}")
        payload = json.loads(message)
        print(
            f"Lambda received eventType={payload.get('eventType')} "
            f"documentId={payload.get('documentId')} s3Key={payload.get('s3Key')}"
        )

    return {"statusCode": 200, "body": "Processed SNS notification"}
