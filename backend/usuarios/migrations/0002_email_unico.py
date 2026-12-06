from django.db import migrations, models


def vaciar_correos_en_blanco(apps, schema_editor):
    CustomUser = apps.get_model("usuarios", "CustomUser")
    CustomUser.objects.filter(email="").update(email=None)


class Migration(migrations.Migration):

    dependencies = [("usuarios", "0001_initial")]

    operations = [
        migrations.AlterField(
            model_name="customuser",
            name="email",
            field=models.EmailField(blank=True, max_length=254, null=True),
        ),
        migrations.RunPython(vaciar_correos_en_blanco, migrations.RunPython.noop),
        migrations.AlterField(
            model_name="customuser",
            name="email",
            field=models.EmailField(blank=True, max_length=254, null=True, unique=True),
        ),
    ]
