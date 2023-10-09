<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content=
    "width=device-width, initial-scale=1.0">
    <title>Send Data</title>

    <style>
        div {
            display: flex;
            justify-content: center;

            margin-top: 5%;
        }

        button {
            padding: 0.6em 1em;
            border: 4px solid #fa725a;
            transition: ease-in-out 0.3s;
            background-color: transparent;
            color: #fa725a;
            font-weight: bolder;
            font-size: 16px;

            cursor: pointer;
        }

        button:hover {
            transform: scale(1.2) rotate(10deg);
            background-color: #fa725a;
            color: white;
        }
    </style>
</head>
<body>
<form id="testForm">
    <div>
        <button id="send_data">Submit</button>
    </div>
</form>

<script>
    var form = document.getElementById('testForm');
    form.onsubmit = function(event){
        var xhr = new XMLHttpRequest();
        var formData = new FormData(form);
        //open the request
        xhr.open('POST','http://develop.inttra.com:8080/auth/login')
        xhr.setRequestHeader("Content-Type", "application/json");
        xhr.setRequestHeader("Access-Control-Allow-Origin", "*")

        //send the form data
        xhr.send(JSON.stringify({ grant_type: 'password', username: 'Sandeep.Gonthkar@e2open.com', password: 'Pednas123$$k'}));

        xhr.onreadystatechange = function() {
            if (xhr.readyState == XMLHttpRequest.DONE) {
                form.reset(); //reset form after AJAX success or do something else
            }
        }
        //Fail the onsubmit to avoid page refresh.
        return false;
    }
</script>

</body>
</html>