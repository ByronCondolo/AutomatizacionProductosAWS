output "url" {
  description = "Front y API (siempre a través del ALB)"
  value       = "http://${aws_lb.principal.dns_name}"
}

output "instancias" {
  value = [for i in aws_instance.api : {
    nombre     = i.tags.Name
    zona       = i.availability_zone
    ip_privada = i.private_ip
    ip_publica = i.public_ip
  }]
}

output "rds_endpoint" {
  value = aws_db_instance.postgres.endpoint
}
