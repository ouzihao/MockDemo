import redis
import time

def monitor_redis(host='127.0.0.1', port=6379):
    conn = redis.Redis(host=host, port=port)
    prev_info = conn.info('stats')

    print("-" * 60)
    print(f"{'Time':<10} | {'QPS':<10} | {'HitRate':<10} | {'Memory':<10} | {'ActiveClients'}")
    print("-" * 60)

    while True:
        time.sleep(1)
        curr_info = conn.info('stats')
        mem_info = conn.info('memory')
        client_info = conn.info('clients')

        # 计算 QPS
        qps = int(curr_info['total_commands_processed']) - int(prev_info['total_commands_processed'])

        # 计算命中率
        hits = int(curr_info['keyspace_hits']) - int(prev_info['keyspace_hits'])
        misses = int(curr_info['keyspace_misses']) - int(prev_info['keyspace_misses'])
        total = hits + misses
        hit_rate = f"{(hits / total * 100):.1f}%" if total > 0 else "0%"

        print(f"{time.strftime('%H:%M:%S'):<10} | {qps:<10} | {hit_rate:<10} | {mem_info['used_memory_human']:<10} | {client_info['connected_clients']}")
        prev_info = curr_info

if __name__ == "__main__":
    try:
        monitor_redis()
    except KeyboardInterrupt:
        print("\nMonitoring stopped.")