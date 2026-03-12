import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    vus: 5,
    duration: '30s',
};

export default function () {
    const res = http.get('http://localhost:8080/process');
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response contains duration': (r) => r.body.includes('Processed in'),
    });
    sleep(1);
}
