- This is a Backend code written in Java, Springboot.
- File is stored using local storage instade of using S3 bucket
- meta data of the files are stored in MySQL to perform queries on it


You can perform below operations with this app API details are given as belove:

baseURL: http://localhost:8080/api/files/

Get Requests:
1. {{baseURL}}list : to get list of all files
2. {{baseURL}}download/{id} : to download file by id 

Post Request:
1. {{baseURL}}upload : to upload a file (upload a file with key:file and value:{file from device})

Delete Request:
1. {{baseURL}}delete/{id} : to delete file by id
