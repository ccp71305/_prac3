<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content=
    "width=device-width, initial-scale=1.0">
    <title>Send Data</title>
</head>
<body>
<form id="testForm" action="/auth/login">
    <div>
        <label for="Token">Token: </label>
        <input type="text" id="authorization" name="authorization"><br><br>
        <label for="syncdomain">Sync Domain: </label>
        <input type="text" id="syncdomain" name="syncdomain" value="true"><br><br>
        <button id="send_data">Submit</button>
    </div>
</form>
</body>
</html>