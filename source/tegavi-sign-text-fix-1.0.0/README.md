# Tegavi Sign Text Fix 1.0.0

A tiny Fabric 1.20.1 client-side compatibility helper for the Tegavi Winter SMP pack.

At Fabric's `preLaunch` stage, before normal mod initialization, it sets
`render_enhanced_signs=false` in `config/enhanced_bes.properties`. All other
Enhanced Block Entities config options are preserved. No server installation is needed.
