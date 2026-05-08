import axios from "axios";
export function uploadFile(form){
return axios.post("http://localhost:8080/api/matching/upload",form,{
    headers: {
      "Content-Type": "multipart/form-data"
    }});
}