import axios from "axios";

export default class ExamService {

    constructor(api_url) {
        this._api_url = api_url;
    }

    list() {
        return axios
            .get(this._api_url + '/api/exams')
            .then(res => res.data)
            .catch(err => {
                console.log(err);
                throw new Error('Unable to get exams list');
            });
    }

    countQuestions(exam) {
        return axios
            .get(this._api_url + '/api/question/exam/' + encodeURIComponent(exam))
            .then(res => res.data);
    }

}
