# frozen_string_literal: true

require 'yaml'

def read_yaml(name)
  YAML.safe_load(File.read(File.join(__dir__, "#{name}.yaml")))
end

def check(condition, message)
  abort "Check failed: #{message}" unless condition
end

# The controller events are fixtures. The routing decision uses the Service.
Pod = Struct.new(:name, :ip, :labels, :ready)
api = { 'app' => 'menu', 'component' => 'api' }
first = Pod.new('api-a', '10.2.0.11', api, true)
second = Pod.new('api-b', '10.2.1.12', api, true)
worker = Pod.new('indexer', '10.2.1.20', api.merge('component' => 'worker'), true)
new_pod = Pod.new('api-c', '10.2.0.34', api, false)
SNAPSHOTS = {
  'Before' => [first, second, worker],
  'Warming' => [second, new_pod, worker],
  'Recovered' => [second, Pod.new(new_pod.name, new_pod.ip, api, true), worker]
}.freeze

def show_pods
  SNAPSHOTS.each do |stage, pods|
    printf "\n%-10s NAME      IP            PHASE     READY     LABELS\n", stage
    pods.each do |pod|
      labels = pod.labels.map { |key, value| "#{key}=#{value}" }.join(',')
      printf "%-10s %-9s %-13s Running   %-7s %s\n", '', pod.name, pod.ip, pod.ready, labels
    end
  end
end

def routes(service)
  selector = service.fetch('selector')
  SNAPSHOTS.transform_values do |pods|
    pods.select do |pod|
      pod.ready && selector.all? { |key, value| pod.labels[key] == value }
    end.map(&:ip)
  end
end

def baseline(deployment, service, container)
  spec = deployment.fetch('spec')
  check(deployment['kind'] == 'Deployment' && deployment['apiVersion'] == 'apps/v1' &&
        deployment.dig('metadata', 'name') == 'menu-api', 'keep the original Deployment identity')
  labels = spec.dig('template', 'metadata', 'labels')
  check(labels == service['selector'] && labels == spec.dig('selector', 'matchLabels'),
        'keep the original selectors and template labels')
  front = service.fetch('ports').first
  port = container.fetch('ports').first
  check(front['port'] == 80 && front['targetPort'] == port['name'] && port['containerPort'] == 8080,
        'keep the HTTP port mapping')
  check(container.dig('readinessProbe', 'httpGet') == { 'path' => '/ready', 'port' => port['name'] },
        'keep the HTTP readiness probe')
  check(container['image'] == 'registry.example.invalid/menu-api:1.4.0', 'keep the API image')
  check(container.dig('resources', 'limits', 'cpu') == '500m', 'keep the CPU limit')
  check(routes(service).values.map(&:size) == [2, 1, 2], 'unexpected routing during recovery')
  puts 'PASS baseline — Service, Deployment and recovery snapshots'
end

def settings(deployment, container)
  hpa = read_yaml('hpa')
  spec = hpa.fetch('spec')
  check(hpa['apiVersion'] == 'autoscaling/v2' && hpa['kind'] == 'HorizontalPodAutoscaler',
        'keep the HPA API version and kind')
  reference = deployment.slice('apiVersion', 'kind').merge('name' => deployment.dig('metadata', 'name'))
  check(spec['scaleTargetRef'] == reference, 'scaleTargetRef must identify the workload')
  metrics = spec.fetch('metrics')
  check(metrics.size == 1 && metrics.first['type'] == 'Resource', 'use one resource metric')
  resource = metrics.first.fetch('resource')
  check(resource['name'] == 'cpu' && resource.dig('target', 'type') == 'Utilization',
        'check the resource name and target type in the field guide')
  low, high = spec.values_at('minReplicas', 'maxReplicas')
  target = resource.dig('target', 'averageUtilization')
  check([low, high, target].all? { |v| v.is_a?(Integer) && v.positive? } && low <= high,
        'use positive integer bounds and target, with minReplicas <= maxReplicas')
  cpu = container.dig('resources', 'requests', 'cpu')
  check(cpu.to_s.match?(/\A[1-9]\d*m\z/) && cpu.to_i <= 500, 'use a positive CPU request in m within the limit')
  [cpu.to_i, target, low, high]
end

def policy(deployment, request, target, low, high)
  check(!deployment.fetch('spec').key?('replicas'), 'check who will own the replica count on reapply')
  check([low, high, target] == [2, 6, 60], 'compare bounds and target with the brief')
  check(120 * 100 == request * target, 'check utilization at 120m of CPU usage')
  puts 'PASS policy — workload, metric, CPU sizing and replica ownership'
end

def recommend(replicas, usage, request, target, low, high)
  utilization = 100.0 * usage / request
  raw = Rational(replicas * usage * 100, request * target).ceil
  [utilization, raw, raw.clamp(low, high)]
end

def replay(config)
  puts 'SAMPLE       PODS   MEAN CPU    UTILIZATION   ROUNDED   BOUNDED'
  [['Quiet', 2, 60], ['Lunch', 2, 200], ['Promotion', 4, 240]].each do |name, count, usage|
    percent, raw, bounded = recommend(count, usage, *config)
    printf "%-12s %4d   %5dm       %6.1f%%     %5d     %5d\n", name, count, usage, percent, raw, bounded
  end
end

def regression(config)
  cases = read_yaml('cases')
  check(cases.is_a?(Array) && !cases.empty?, 'cases.yaml must be a list of samples')
  request, target, low, high = config
  at_target = false
  cases.each do |row|
    name, count, usage, expected = row.values_at('name', 'replicas', 'mean_cpu_m', 'expected')
    check([count, usage, expected].all? { |v| v.is_a?(Integer) && v >= 0 } && count.positive?,
          'each sample needs integer replicas, mean_cpu_m and expected')
    actual = recommend(count, usage, *config).last
    check(actual == expected, "#{name}: expected #{expected}, calculated #{actual}")
    puts "PASS #{name} — #{actual} replicas"
    at_target ||= count > low && count < high && usage * 100 == request * target
  end
  check(at_target, 'add an at-target case strictly inside the replica bounds')
end

begin
  $stdout.sync = true
  deployment = read_yaml('deployment')
  container = deployment.fetch('spec').fetch('template').fetch('spec').fetch('containers').fetch(0)
  service = read_yaml('service').fetch('spec')
  case ARGV.first
  when 'baseline' then baseline(deployment, service, container)
  when 'pods' then show_pods
  when 'routes'
    routes(service).each { |stage, ips| puts "#{stage}: #{ips.join(', ')}" }
  when 'check', 'scale', 'test'
    baseline(deployment, service, container)
    config = settings(deployment, container)
    if ARGV.first == 'scale'
      replay(config)
    else
      policy(deployment, *config)
      regression(config) if ARGV.first == 'test'
    end
  else
    abort 'Usage: ./lab baseline|pods|routes|check|scale|test'
  end
rescue Psych::Exception, KeyError, IndexError, TypeError, NoMethodError, Errno::ENOENT => e
  abort "Check YAML syntax and structure: #{e.message}"
end
