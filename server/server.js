import http from 'node:http';
import { timingSafeEqual } from 'node:crypto';

const {
    APP_TOKEN,
    OPENAI_API_KEY,
    AI_MODEL = 'gpt-4o-mini',
    PORT = '3000'
} = process.env;

if (!APP_TOKEN || APP_TOKEN.length < 32 || !OPENAI_API_KEY) {
    console.error(
        'Set APP_TOKEN (32+ chars) and OPENAI_API_KEY'
    );
    process.exit(1);
}

function equal(a, b) {
    const x = Buffer.from(a);
    const y = Buffer.from(b);

    return x.length === y.length && timingSafeEqual(x, y);
}

function reply(res, status, data) {
    res.writeHead(status, {
        'Content-Type': 'application/json',
        'Cache-Control': 'no-store'
    });

    res.end(JSON.stringify(data));
}

http.createServer(async (req, res) => {

    if (req.method === 'GET' && req.url === '/health') {
        return reply(res, 200, { ok: true });
    }

    if (req.method !== 'POST' || req.url !== '/api/chat') {
        return reply(res, 404, { reply: 'Not found' });
    }

    if (!equal(
        req.headers.authorization || '',
        `Bearer ${APP_TOKEN}`
    )) {
        return reply(res, 401, { reply: 'Invalid app token' });
    }

    try {
        let body = '';

        for await (const chunk of req) {
            body += chunk;

            if (Buffer.byteLength(body) > 64000) {
                return reply(res, 413, {
                    reply: 'Message too large'
                });
            }
        }

        const { messages } = JSON.parse(body);

        if (
            !Array.isArray(messages) ||
            !messages.length ||
            messages.length > 100 ||
            messages.some(m =>
                !m ||
                !['user', 'assistant'].includes(m.role) ||
                typeof m.content !== 'string' ||
                m.content.length > 12000
            )
        ) {
            return reply(res, 400, {
                reply: 'Invalid messages'
            });
        }

        const r = await fetch(
            'https://api.openai.com/v1/chat/completions',
            {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${OPENAI_API_KEY}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    model: AI_MODEL,
                    messages: [
                        {
                            role: 'system',
                            content:
                                'You are NIGHT AI, a helpful assistant. ' +
                                'Respond in the user language. ' +
                                'Be honest about your capabilities. ' +
                                'You cannot execute actions or install apps.'
                        },
                        ...messages.slice(-20)
                    ]
                }),
                signal: AbortSignal.timeout(50000)
            }
        );

        if (!r.ok) {
            return reply(res, 502, {
                reply: 'AI provider error; check server configuration and quota.'
            });
        }

        const data = await r.json();

        return reply(res, 200, {
            reply: data.choices?.[0]?.message?.content || ''
        });

    } catch {
        return reply(res, 400, {
            reply: 'Request failed. Check connection and server.'
        });
    }

}).listen(Number(PORT), '0.0.0.0');
