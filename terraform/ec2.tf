# Amazon Linux 2023 más reciente (no hay que fijar el ID de la AMI)
data "aws_ami" "amazon_linux" {
  most_recent = true
  owners      = ["amazon"]

  filter {
    name   = "name"
    values = ["al2023-ami-2023.*-x86_64"]
  }
}

resource "aws_instance" "api" {
  count                       = var.numero_instancias
  ami                         = data.aws_ami.amazon_linux.id
  instance_type               = var.tipo_instancia
  key_name                    = var.nombre_llave != "" ? var.nombre_llave : null
  subnet_id                   = element(local.subredes, count.index) # reparte entre zonas
  vpc_security_group_ids      = [aws_security_group.ec2.id]
  associate_public_ip_address = true

  # Script de arranque: clona el repo, escribe el .env y levanta Apache + API
  user_data = replace(templatefile("${path.module}/instalar.sh.tftpl", {
    repo_url    = var.repo_url
    db_host     = aws_db_instance.postgres.address
    db_port     = aws_db_instance.postgres.port
    db_nombre   = var.db_nombre
    db_usuario  = var.db_usuario
    db_password = var.db_password
  }), "\r", "")
  user_data_replace_on_change = true

  tags = { Name = "productos-api-${count.index + 1}" }

  lifecycle {
    ignore_changes = [ami]
  }

  depends_on = [
    aws_vpc_security_group_egress_rule.ec2_salida,
    aws_vpc_security_group_ingress_rule.rds_postgres,
  ]
}
