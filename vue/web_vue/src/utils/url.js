const DEFAULT_DEV_PORT = '8080'; // 本地后端端口，需要改就改这里

// 给本机地址补默认端口："http://127.0.0.1" → "http://127.0.0.1:8080"
function withDefaultPort(base, port = DEFAULT_DEV_PORT) {
  if (!base) return base;
  return base.replace(
    /^(https?:\/\/)([^/:]+)(:\d+)?/i,
    (match, scheme, host, portPart) => {
      // 已经有端口，原样返回
      if (portPart) return match;
      // 只给本机地址补端口，避免把线上域名补成 :8080
      if (/^(127\.0\.0\.1|localhost|0\.0\.0\.0)$/i.test(host)) {
        return `${scheme}${host}:${port}`;
      }
      return match;
    }
  );
}

export function resolveApiUrl(path = '') {
  let base = (process.env.VUE_APP_BASE_API || '').replace(/\/+$/, '');

  // 1) 缺协议就补协议（127.0.0.1:8080 / huangw.top 都要补）
  if (base && !/^https?:\/\//i.test(base) && !base.startsWith('/')) {
    const scheme = window.location.protocol === 'https:' ? 'https://' : 'http://';
    base = scheme + base;
  }

  // 2) 本机地址缺端口就补 :8080
  base = withDefaultPort(base);

  // 3) 拼路径
  if (path && !path.startsWith('/')) path = '/' + path;
  return base + path;
}