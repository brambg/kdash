# kdash

Simple k8s "dashboard"

Reads contexts and namespaces from `~/.kdash/config.yml`, and shows pod status a la `kubectl get pods`, but colorized.

## config.yml example
```yaml
contexts:
  - name: context-name
    id: context-id
    namespaces:
      - namespace-name
```