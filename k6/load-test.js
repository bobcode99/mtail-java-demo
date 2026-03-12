import http from 'k6/http';
import { check, sleep } from 'k6';

const names = ['Alice', 'Bob', 'Charlie', 'Diana', 'Eve', 'Frank', 'Grace', 'Hank'];

export const options = {
    vus: 5,
    duration: '30s',
};

export default function () {
    const name = names[Math.floor(Math.random() * names.length)];
    const res = http.get(`http://localhost:8080/process?name=${name}`);
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response contains duration': (r) => r.body.includes('Processed in'),
    });
    sleep(1);
}
