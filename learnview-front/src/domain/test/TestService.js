import axios from "axios";

// the API reports problems as { msg: "..." } in a normal response
function unwrap(res) {
    if (res.data && res.data.msg)
        throw new Error(res.data.msg);
    return res.data;
}

function failed(what) {
    return err => {
        console.log(err);
        throw new Error('Unable to ' + what + (err.response
            ? ' (HTTP ' + err.response.status + ')'
            : ': the API did not answer'));
    };
}

export default class TestService {

    constructor(api_url) {
        this._api_url = api_url;
    }

    list() {
        return axios
            .get(this._api_url + '/api/tests')
            .then(res => res.data)
            .catch(err => {
                console.log(err);
                throw new Error('Unable to get tests');
            });
    }

    /** Starts a test; resolves to { test, question, position, choose }. */
    start(username, exam) {
        return axios
            .post(this._api_url + '/api/test', { username, exam })
            .then(unwrap, failed('start the test'));
    }

    /** A question of a running test; without a position, the first one not answered yet. */
    question(testID, position) {
        return axios
            .post(this._api_url + '/api/test/question', { testID, position: position ? String(position) : null })
            .then(unwrap, failed('load the question'));
    }

    /** Saves an answer; resolves to the next question, or to { test } with test.completed when it was the last. */
    answer(testID, questionID, position, options) {
        return axios
            .post(this._api_url + '/api/test/next-question', { testID, questionID, position, options })
            .then(unwrap, failed('save the answer'));
    }

    /** One question of a completed test, with the correct options and the user's answer. */
    result(testID, position) {
        return axios
            .post(this._api_url + '/api/test/results', { testID, position: String(position) })
            .then(unwrap, failed('load the results'));
    }

}
